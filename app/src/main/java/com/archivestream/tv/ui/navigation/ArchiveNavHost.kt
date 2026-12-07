package com.archivestream.tv.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.archivestream.tv.data.remote.control.RemoteCommand
import com.archivestream.tv.data.remote.control.RemoteControlController
import com.archivestream.tv.ui.screens.collection.CollectionScreen
import com.archivestream.tv.ui.screens.collection.CollectionViewModel
import com.archivestream.tv.ui.screens.details.DetailsScreen
import com.archivestream.tv.ui.screens.details.DetailsViewModel
import com.archivestream.tv.ui.screens.favorites.FavoritesScreen
import com.archivestream.tv.ui.screens.favorites.FavoritesViewModel
import com.archivestream.tv.ui.screens.history.HistoryScreen
import com.archivestream.tv.ui.screens.history.HistoryViewModel
import com.archivestream.tv.ui.screens.home.HomeScreen
import com.archivestream.tv.ui.screens.home.HomeViewModel
import com.archivestream.tv.ui.screens.player.PlayerQueueHolder
import com.archivestream.tv.ui.screens.player.PlayerScreen
import com.archivestream.tv.ui.screens.player.PlayerViewModel
import com.archivestream.tv.ui.screens.rss.RssChannelsScreen
import com.archivestream.tv.ui.screens.rss.RssChannelsViewModel
import com.archivestream.tv.ui.screens.search.SearchScreen
import com.archivestream.tv.ui.screens.search.SearchViewModel
import com.archivestream.tv.ui.screens.settings.SettingsScreen
import com.archivestream.tv.ui.screens.settings.SettingsViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val TOP_LEVEL_ROUTES = TopLevelDestination.entries.map { it.route }.toSet()

@Composable
fun ArchiveNavHost(
    remoteControlController: RemoteControlController? = null,
    isSplashActive: Boolean = false,
    onHomeFirstContentReady: () -> Unit = {},
    homeShortcutEvents: Flow<Unit> = emptyFlow(),
    onPlayerRouteActiveChanged: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var pendingRemoteSearchQuery by remember { mutableStateOf<String?>(null) }
    var pendingCreatorFilter by remember { mutableStateOf<String?>(null) }

    val isPlayerRoute = currentRoute?.startsWith("player/") == true
    val navigateToDetails: (String) -> Unit = { id ->
        navController.openSecondaryRoute(SecondaryRouteKind.DETAILS, id)
    }
    val navigateToCollection: (String) -> Unit = { collectionId ->
        navController.openSecondaryRoute(SecondaryRouteKind.COLLECTION, collectionId)
    }
    val navigateTopLevel: (TopLevelDestination) -> Unit = { destination ->
        navController.openTopLevelRoute(destination, currentRoute)
    }

    LaunchedEffect(isPlayerRoute) {
        onPlayerRouteActiveChanged(isPlayerRoute)
    }

    LaunchedEffect(homeShortcutEvents) {
        homeShortcutEvents.collect {
            if (!isPlayerRoute && currentRoute != TopLevelDestination.HOME.route) {
                navigateTopLevel(TopLevelDestination.HOME)
            }
        }
    }

    LaunchedEffect(remoteControlController) {
        remoteControlController?.commands?.collect { command ->
            dispatchRemoteCommand(
                command = command,
                navigateTopLevel = navigateTopLevel,
                navigateToDetails = navigateToDetails,
                navigateToCollection = navigateToCollection,
                onSearchQuery = { pendingRemoteSearchQuery = it }
            )
        }
    }

    TvAppShell(
        currentRoute = currentRoute,
        showSideRail = !isPlayerRoute,
        isSplashActive = isSplashActive,
        onSelectDestination = navigateTopLevel
    ) {
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route
        ) {
            registerPrimaryRoutes(
                navController = navController,
                isSplashActive = isSplashActive,
                onHomeFirstContentReady = onHomeFirstContentReady,
                pendingRemoteSearchQuery = pendingRemoteSearchQuery,
                onConsumePendingRemoteQuery = { pendingRemoteSearchQuery = null },
                pendingCreatorFilter = pendingCreatorFilter,
                onConsumePendingCreatorFilter = { pendingCreatorFilter = null },
                navigateToDetails = navigateToDetails,
                navigateToCollection = navigateToCollection,
                navigateTopLevel = navigateTopLevel
            )
            registerSecondaryAndMediaRoutes(
                navController = navController,
                navigateToDetails = navigateToDetails,
                navigateToCollection = navigateToCollection,
                navigateTopLevel = navigateTopLevel,
                onPendingCreatorFilter = { pendingCreatorFilter = it }
            )
        }
    }
}

private fun dispatchRemoteCommand(
    command: RemoteCommand,
    navigateTopLevel: (TopLevelDestination) -> Unit,
    navigateToDetails: (String) -> Unit,
    navigateToCollection: (String) -> Unit,
    onSearchQuery: (String) -> Unit
) {
    when (command) {
        is RemoteCommand.Navigate -> {
            TopLevelDestination.entries
                .firstOrNull { it.route == command.route }
                ?.let(navigateTopLevel)
        }
        is RemoteCommand.OpenDetails -> navigateToDetails(command.identifier)
        is RemoteCommand.OpenCollection -> navigateToCollection(command.collectionId)
        is RemoteCommand.OpenSearch -> {
            onSearchQuery(command.query)
            navigateTopLevel(TopLevelDestination.SEARCH)
        }
        is RemoteCommand.Key -> Unit
    }
}

private fun NavHostController.openSecondaryRoute(
    kind: SecondaryRouteKind,
    id: String
) {
    val normalizedId = id.trim()
    if (normalizedId.isBlank()) return
    val snapshot = currentBackStack.value.map(::toSnapshotEntry)
    val targetRoute = buildSecondaryRoute(kind, normalizedId)
    when (val action = resolveSecondaryNavigationAction(kind, normalizedId, snapshot, TOP_LEVEL_ROUTES)) {
        SecondaryNavAction.Ignore -> Unit
        SecondaryNavAction.PopToPrevious -> {
            if (!popBackStack()) navigate(targetRoute)
        }
        is SecondaryNavAction.Push -> navigateToSecondary(targetRoute, action.popUpToRoute)
    }
}

private fun toSnapshotEntry(entry: NavBackStackEntry): NavStackSnapshotEntry {
    val route = entry.destination.route
    val argValue = when (route) {
        SecondaryRouteKind.DETAILS.routePattern -> entry.arguments?.getString(SecondaryRouteKind.DETAILS.argKey)
        SecondaryRouteKind.COLLECTION.routePattern -> entry.arguments?.getString(SecondaryRouteKind.COLLECTION.argKey)
        else -> null
    }
    return NavStackSnapshotEntry(route = route, argValue = argValue)
}

private fun buildSecondaryRoute(kind: SecondaryRouteKind, id: String): String {
    val encoded = Uri.encode(id)
    return when (kind) {
        SecondaryRouteKind.DETAILS -> "details/$encoded"
        SecondaryRouteKind.COLLECTION -> "collection/$encoded"
    }
}

private fun NavHostController.navigateToSecondary(
    targetRoute: String,
    popUpToRoute: String?
) {
    if (popUpToRoute == null) {
        navigate(targetRoute)
        return
    }
    navigate(targetRoute) {
        popUpTo(popUpToRoute) {
            inclusive = false
        }
    }
}

private fun NavHostController.openTopLevelRoute(
    destination: TopLevelDestination,
    currentRoute: String?
) {
    val onTopLevelTab = currentRoute in TOP_LEVEL_ROUTES
    if (!onTopLevelTab && destination == TopLevelDestination.HOME) {
        popToHomeRoot()
        return
    }
    if (currentRoute == destination.route) return
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = onTopLevelTab
        }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.popToHomeRoot() {
    val popped = popBackStack(TopLevelDestination.HOME.route, inclusive = false)
    if (popped) return
    navigate(TopLevelDestination.HOME.route) {
        popUpTo(graph.findStartDestination().id) {
            inclusive = false
        }
        launchSingleTop = true
    }
}

private fun NavGraphBuilder.registerPrimaryRoutes(
    navController: NavHostController,
    isSplashActive: Boolean,
    onHomeFirstContentReady: () -> Unit,
    pendingRemoteSearchQuery: String?,
    onConsumePendingRemoteQuery: () -> Unit,
    pendingCreatorFilter: String?,
    onConsumePendingCreatorFilter: () -> Unit,
    navigateToDetails: (String) -> Unit,
    navigateToCollection: (String) -> Unit,
    navigateTopLevel: (TopLevelDestination) -> Unit
) {
    composable(TopLevelDestination.HOME.route) {
        val vm: HomeViewModel = hiltViewModel()
        HomeScreen(
            viewModel = vm,
            onOpenDetails = navigateToDetails,
            onOpenCollection = navigateToCollection,
            onContinueWatching = { id ->
                navController.navigate(buildPlayerRoute(id = id))
            },
            isSplashActive = isSplashActive,
            onFirstContentReady = onHomeFirstContentReady
        )
    }

    composable(TopLevelDestination.SEARCH.route) {
        val vm: SearchViewModel = hiltViewModel()
        SearchScreen(
            viewModel = vm,
            onOpenDetails = navigateToDetails,
            onOpenCollection = navigateToCollection,
            pendingRemoteQuery = pendingRemoteSearchQuery,
            onConsumePendingRemoteQuery = onConsumePendingRemoteQuery,
            pendingCreatorFilter = pendingCreatorFilter,
            onConsumePendingCreatorFilter = onConsumePendingCreatorFilter
        )
    }

    composable(TopLevelDestination.FAVORITES.route) {
        val vm: FavoritesViewModel = hiltViewModel()
        FavoritesScreen(
            viewModel = vm,
            onOpenDetails = navigateToDetails,
            onOpenCollection = navigateToCollection,
            onOpenSettings = { navigateTopLevel(TopLevelDestination.SETTINGS) }
        )
    }

    composable(TopLevelDestination.HISTORY.route) {
        val vm: HistoryViewModel = hiltViewModel()
        HistoryScreen(
            viewModel = vm,
            onContinueWatching = { id ->
                navController.navigate(buildPlayerRoute(id = id))
            },
            onOpenDetails = navigateToDetails
        )
    }

    composable(TopLevelDestination.RSS.route) {
        val vm: RssChannelsViewModel = hiltViewModel()
        RssChannelsScreen(viewModel = vm)
    }

    composable(TopLevelDestination.SETTINGS.route) {
        val vm: SettingsViewModel = hiltViewModel()
        SettingsScreen(viewModel = vm)
    }
}

private fun NavGraphBuilder.registerSecondaryAndMediaRoutes(
    navController: NavHostController,
    navigateToDetails: (String) -> Unit,
    navigateToCollection: (String) -> Unit,
    navigateTopLevel: (TopLevelDestination) -> Unit,
    onPendingCreatorFilter: (String) -> Unit
) {
    composable(
        route = "collection/{collectionId}",
        arguments = listOf(navArgument("collectionId") { type = NavType.StringType })
    ) {
        val vm: CollectionViewModel = hiltViewModel()
        CollectionScreen(
            viewModel = vm,
            onBack = { navController.popBackStack() },
            onOpenSubCollection = navigateToCollection,
            onOpenDetails = navigateToDetails,
            onPlayPlaylist = { ids, startIndex ->
                val firstId = ids.getOrElse(startIndex) { ids.firstOrNull().orEmpty() }
                navController.navigate(
                    buildPlayerRoute(id = firstId, queueIds = ids.take(40), startIndex = startIndex)
                )
            },
            onPlayDirect = { id ->
                val resolvedQueue = PlayerQueueHolder.resolveQueueFor(id)
                navController.navigate(
                    buildPlayerRoute(
                        id = id,
                        queueIds = resolvedQueue?.first.orEmpty(),
                        startIndex = resolvedQueue?.second ?: 0
                    )
                )
            }
        )
    }

    composable(
        route = "details/{identifier}",
        arguments = listOf(navArgument("identifier") { type = NavType.StringType })
    ) {
        val vm: DetailsViewModel = hiltViewModel()
        DetailsScreen(
            viewModel = vm,
            onBack = { navController.popBackStack() },
            onPlay = { id, fileName, trackIndex ->
                val resolvedQueue = if (fileName.isNullOrBlank() && trackIndex < 0) {
                    PlayerQueueHolder.resolveQueueFor(id)
                } else {
                    null
                }
                navController.navigate(
                    buildPlayerRoute(
                        id = id,
                        queueIds = resolvedQueue?.first.orEmpty(),
                        startIndex = resolvedQueue?.second ?: 0,
                        fileName = fileName.orEmpty(),
                        trackIndex = trackIndex
                    )
                )
            },
            onOpenDetails = navigateToDetails,
            onOpenCollection = navigateToCollection,
            onSearchByCreator = { creator ->
                onPendingCreatorFilter(creator)
                navigateTopLevel(TopLevelDestination.SEARCH)
            },
            onRedirectToCollection = { collectionId ->
                navController.navigate("collection/${Uri.encode(collectionId)}") {
                    popUpTo("details/{identifier}") { inclusive = true }
                }
            }
        )
    }

    composable(
        route = "player/{identifier}?queue={queue}&index={index}&fileName={fileName}&trackIndex={trackIndex}",
        arguments = listOf(
            navArgument("identifier") { type = NavType.StringType },
            navArgument("queue") { type = NavType.StringType; defaultValue = "" },
            navArgument("index") { type = NavType.IntType; defaultValue = 0 },
            navArgument("fileName") { type = NavType.StringType; defaultValue = "" },
            navArgument("trackIndex") { type = NavType.IntType; defaultValue = -1 }
        )
    ) {
        val vm: PlayerViewModel = hiltViewModel()
        PlayerScreen(viewModel = vm, onBack = { navController.popBackStack() })
    }
}

private fun buildPlayerRoute(
    id: String,
    queueIds: List<String> = emptyList(),
    startIndex: Int = 0,
    fileName: String = "",
    trackIndex: Int = -1
): String {
    val encodedQueue = Uri.encode(queueIds.joinToString(","))
    val encodedFile = Uri.encode(fileName)
    return "player/${Uri.encode(id)}?queue=$encodedQueue&index=$startIndex&fileName=$encodedFile&trackIndex=$trackIndex"
}
