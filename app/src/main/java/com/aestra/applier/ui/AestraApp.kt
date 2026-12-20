package com.aestra.applier.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aestra.applier.MainViewModel
import com.aestra.applier.R

private data class Tab(val route: String, val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", R.string.tab_home, Icons.Filled.Home),
    Tab("explore", R.string.tab_explore, Icons.Filled.Search),
    Tab("apply", R.string.tab_apply, Icons.Filled.Star),
    Tab("saved", R.string.tab_saved, Icons.Filled.Favorite),
    Tab("profile", R.string.tab_profile, Icons.Filled.Person),
)

private fun NavHostController.goTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AestraApp(vm: MainViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val snack = remember { SnackbarHostState() }
    val ctx = LocalContext.current

    LaunchedEffect(vm.message) {
        val m = vm.message ?: return@LaunchedEffect
        val text = if (m.arg != null) ctx.getString(m.res, m.arg) else ctx.getString(m.res)
        val r = snack.showSnackbar(
            message = text,
            actionLabel = if (m.undoable) ctx.getString(R.string.undo) else null,
            duration = SnackbarDuration.Long,
        )
        vm.consumeMessage()
        if (r == SnackbarResult.ActionPerformed) vm.undo()
    }

    Scaffold(
        containerColor = AxBg,
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar(containerColor = AxNav) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { nav.goTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AxAccent, selectedTextColor = AxAccent,
                                unselectedIconColor = AxDim, unselectedTextColor = AxDim,
                                indicatorColor = androidx.compose.ui.graphics.Color(0xFF2A2250),
                            ),
                        )
                    }
                }
            }
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            NavHost(nav, startDestination = "home") {
                composable("home") { HomeScreen(vm, onOpen = { nav.navigate("detail/$it") }, onExplore = { nav.goTab("explore") }) }
                composable("explore") { ExploreScreen(vm, onOpen = { nav.navigate("detail/$it") }) }
                composable("apply") { ApplyScreen(vm) }
                composable("saved") { SavedScreen(vm, onOpen = { nav.navigate("detail/$it") }) }
                composable("profile") { ProfileScreen(vm, onOpen = { nav.navigate("detail/$it") }) }
                composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                    DetailScreen(vm, e.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() })
                }
            }
        }
    }
}
