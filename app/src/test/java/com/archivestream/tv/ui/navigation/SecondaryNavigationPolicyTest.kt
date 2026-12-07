package com.archivestream.tv.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class SecondaryNavigationPolicyTest {

    private val topLevelRoutes = TopLevelDestination.entries.map { it.route }.toSet()

    @Test
    fun `opening fresh details or collection from home pushes without popUpTo`() {
        val stack = listOf(NavStackSnapshotEntry(TopLevelDestination.HOME.route, null))

        val detailsAction = resolveSecondaryNavigationAction(
            targetKind = SecondaryRouteKind.DETAILS,
            targetId = "item_a",
            backStack = stack,
            topLevelRoutes = topLevelRoutes
        )
        val collectionAction = resolveSecondaryNavigationAction(
            targetKind = SecondaryRouteKind.COLLECTION,
            targetId = "col_1",
            backStack = stack,
            topLevelRoutes = topLevelRoutes
        )

        assertEquals(SecondaryNavAction.Push(popUpToRoute = null), detailsAction)
        assertEquals(SecondaryNavAction.Push(popUpToRoute = null), collectionAction)
    }

    @Test
    fun `clicking same details or collection already on top ignores navigation`() {
        val detailsStack = listOf(
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_a")
        )
        val collectionStack = listOf(
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(SecondaryRouteKind.COLLECTION.routePattern, "col_1")
        )

        assertEquals(
            SecondaryNavAction.Ignore,
            resolveSecondaryNavigationAction(SecondaryRouteKind.DETAILS, "item_a", detailsStack, topLevelRoutes)
        )
        assertEquals(
            SecondaryNavAction.Ignore,
            resolveSecondaryNavigationAction(SecondaryRouteKind.COLLECTION, "col_1", collectionStack, topLevelRoutes)
        )
    }

    @Test
    fun `clicking immediately previous details or parent collection pops to previous`() {
        val detailsStack = listOf(
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_a"),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_b")
        )
        val collectionStack = listOf(
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(SecondaryRouteKind.COLLECTION.routePattern, "col_pai"),
            NavStackSnapshotEntry(SecondaryRouteKind.COLLECTION.routePattern, "col_filha")
        )

        assertEquals(
            SecondaryNavAction.PopToPrevious,
            resolveSecondaryNavigationAction(SecondaryRouteKind.DETAILS, "item_a", detailsStack, topLevelRoutes)
        )
        assertEquals(
            SecondaryNavAction.PopToPrevious,
            resolveSecondaryNavigationAction(SecondaryRouteKind.COLLECTION, "col_pai", collectionStack, topLevelRoutes)
        )
    }

    @Test
    fun `reopening already visited item or collection deeper in stack pushes on top`() {
        val deepDetailsStack = listOf(
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_a"),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_b"),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_c")
        )
        val deepCollectionStack = listOf(
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(SecondaryRouteKind.COLLECTION.routePattern, "col_1"),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_a"),
            NavStackSnapshotEntry(SecondaryRouteKind.COLLECTION.routePattern, "col_2")
        )

        assertEquals(
            SecondaryNavAction.Push(popUpToRoute = null),
            resolveSecondaryNavigationAction(SecondaryRouteKind.DETAILS, "item_a", deepDetailsStack, topLevelRoutes)
        )
        assertEquals(
            SecondaryNavAction.Push(popUpToRoute = null),
            resolveSecondaryNavigationAction(SecondaryRouteKind.COLLECTION, "col_1", deepCollectionStack, topLevelRoutes)
        )
    }

    @Test
    fun `same identifier with different route kind pushes instead of ignoring`() {
        val stack = listOf(
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "archive_id")
        )

        val action = resolveSecondaryNavigationAction(
            targetKind = SecondaryRouteKind.COLLECTION,
            targetId = "archive_id",
            backStack = stack,
            topLevelRoutes = topLevelRoutes
        )

        assertEquals(SecondaryNavAction.Push(popUpToRoute = null), action)
    }

    @Test
    fun `reaching max secondary depth trims back to current top level anchor or home fallback`() {
        val searchStack = listOf(NavStackSnapshotEntry(TopLevelDestination.SEARCH.route, null)) +
            (1..MAX_SECONDARY_BACK_STACK_DEPTH).map { idx ->
                NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_$idx")
            }

        val cappedOnSearch = resolveSecondaryNavigationAction(
            targetKind = SecondaryRouteKind.DETAILS,
            targetId = "item_next",
            backStack = searchStack,
            topLevelRoutes = topLevelRoutes
        )

        assertEquals(SecondaryNavAction.Push(popUpToRoute = TopLevelDestination.SEARCH.route), cappedOnSearch)

        val stackWithoutTopLevel = (1..MAX_SECONDARY_BACK_STACK_DEPTH).map { idx ->
            NavStackSnapshotEntry(SecondaryRouteKind.COLLECTION.routePattern, "col_$idx")
        }
        val cappedFallbackHome = resolveSecondaryNavigationAction(
            targetKind = SecondaryRouteKind.COLLECTION,
            targetId = "col_next",
            backStack = stackWithoutTopLevel,
            topLevelRoutes = topLevelRoutes
        )

        assertEquals(SecondaryNavAction.Push(popUpToRoute = TopLevelDestination.HOME.route), cappedFallbackHome)
    }

    @Test
    fun `null graph routes do not affect top previous or depth calculation`() {
        val stackWithNullGraph = listOf(
            NavStackSnapshotEntry(null, null),
            NavStackSnapshotEntry(TopLevelDestination.HOME.route, null),
            NavStackSnapshotEntry(null, null),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_a"),
            NavStackSnapshotEntry(null, null),
            NavStackSnapshotEntry(SecondaryRouteKind.DETAILS.routePattern, "item_b"),
            NavStackSnapshotEntry(null, null)
        )

        assertEquals(
            SecondaryNavAction.Ignore,
            resolveSecondaryNavigationAction(SecondaryRouteKind.DETAILS, "item_b", stackWithNullGraph, topLevelRoutes)
        )
        assertEquals(
            SecondaryNavAction.PopToPrevious,
            resolveSecondaryNavigationAction(SecondaryRouteKind.DETAILS, "item_a", stackWithNullGraph, topLevelRoutes)
        )
    }
}
