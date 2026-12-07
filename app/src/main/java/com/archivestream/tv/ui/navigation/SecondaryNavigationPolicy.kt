package com.archivestream.tv.ui.navigation

internal const val MAX_SECONDARY_BACK_STACK_DEPTH = 10

internal enum class SecondaryRouteKind(
    val routePattern: String,
    val argKey: String
) {
    DETAILS(
        routePattern = "details/{identifier}",
        argKey = "identifier"
    ),
    COLLECTION(
        routePattern = "collection/{collectionId}",
        argKey = "collectionId"
    )
}

internal data class NavStackSnapshotEntry(
    val route: String?,
    val argValue: String?
)

internal sealed interface SecondaryNavAction {
    data object Ignore : SecondaryNavAction
    data object PopToPrevious : SecondaryNavAction
    data class Push(val popUpToRoute: String? = null) : SecondaryNavAction
}

internal fun resolveSecondaryNavigationAction(
    targetKind: SecondaryRouteKind,
    targetId: String,
    backStack: List<NavStackSnapshotEntry>,
    topLevelRoutes: Set<String>,
    maxSecondaryDepth: Int = MAX_SECONDARY_BACK_STACK_DEPTH
): SecondaryNavAction {
    val entries = backStack.filter { it.route != null }
    if (entries.lastOrNull().matchesSecondary(targetKind, targetId)) {
        return SecondaryNavAction.Ignore
    }
    if (entries.getOrNull(entries.lastIndex - 1).matchesSecondary(targetKind, targetId)) {
        return SecondaryNavAction.PopToPrevious
    }
    val lastTopLevelIndex = entries.indexOfLast { it.route in topLevelRoutes }
    val secondaryDepth = countTrailingSecondaryEntries(entries, lastTopLevelIndex)
    if (secondaryDepth < maxSecondaryDepth) {
        return SecondaryNavAction.Push(popUpToRoute = null)
    }
    val anchorRoute = entries.getOrNull(lastTopLevelIndex)?.route ?: TopLevelDestination.HOME.route
    return SecondaryNavAction.Push(popUpToRoute = anchorRoute)
}

private fun NavStackSnapshotEntry?.matchesSecondary(
    targetKind: SecondaryRouteKind,
    targetId: String
): Boolean = this != null && route == targetKind.routePattern && argValue == targetId

private fun countTrailingSecondaryEntries(
    entries: List<NavStackSnapshotEntry>,
    lastTopLevelIndex: Int
): Int {
    val startIndex = if (lastTopLevelIndex >= 0) lastTopLevelIndex + 1 else 0
    return entries
        .drop(startIndex)
        .count { entry ->
            entry.route == SecondaryRouteKind.DETAILS.routePattern ||
                entry.route == SecondaryRouteKind.COLLECTION.routePattern
        }
}
