package it.argosoft.didup.famiglia

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import it.argosoft.didup.famiglia.data.DemoData
import it.argosoft.didup.famiglia.ui.components.AppIcons
import it.argosoft.didup.famiglia.ui.screens.AppelloScreen
import it.argosoft.didup.famiglia.ui.screens.BachecaScreen
import it.argosoft.didup.famiglia.ui.screens.ComunicazioniScreen
import it.argosoft.didup.famiglia.ui.screens.CompitiScreen
import it.argosoft.didup.famiglia.ui.screens.DiarioScreen
import it.argosoft.didup.famiglia.ui.screens.LoginScreen
import it.argosoft.didup.famiglia.ui.screens.MensaScreen
import it.argosoft.didup.famiglia.ui.screens.MenuScreen
import it.argosoft.didup.famiglia.ui.screens.NoteScreen
import it.argosoft.didup.famiglia.ui.screens.OrarioScreen
import it.argosoft.didup.famiglia.ui.screens.PagellaScreen
import it.argosoft.didup.famiglia.ui.screens.PanoramicaScreen
import it.argosoft.didup.famiglia.ui.screens.PlaceholderScreen
import it.argosoft.didup.famiglia.ui.screens.ProfiloScreen
import it.argosoft.didup.famiglia.ui.screens.RicevimentoScreen
import it.argosoft.didup.famiglia.ui.screens.TasseScreen
import it.argosoft.didup.famiglia.ui.screens.VotiScreen

private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab("panoramica", "Panoramica", Icons.Default.Home),
    BottomTab("diario", "Diario", AppIcons.Calendar),
    BottomTab("menu", "Menu", Icons.Default.Menu),
)

@Composable
fun DidUpApp(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = "login",
        enterTransition = { fadeIn(tween(220)) },
        exitTransition = { fadeOut(tween(160)) },
    ) {
        composable("login") {
            LoginScreen(onLoggedIn = {
                navController.navigate("main") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("main") { MainTabs(onOpen = { id -> navigateToDetail(navController, id) }) }
        composable("voti") { VotiScreen(onBack = { navController.popBackStack() }) }
        composable("orario") { OrarioScreen(onBack = { navController.popBackStack() }) }
        composable("bacheca") { BachecaScreen(onBack = { navController.popBackStack() }) }
        composable("compiti") { CompitiScreen(onBack = { navController.popBackStack() }) }
        composable("note") { NoteScreen(onBack = { navController.popBackStack() }) }
        composable("tasse") { TasseScreen(onBack = { navController.popBackStack() }) }
        composable("ricevimento") { RicevimentoScreen(onBack = { navController.popBackStack() }) }
        composable("pagella") { PagellaScreen(onBack = { navController.popBackStack() }) }
        composable("appello") { AppelloScreen(onBack = { navController.popBackStack() }) }
        composable("mensa") { MensaScreen(onBack = { navController.popBackStack() }) }
        composable("comunicazioni") { ComunicazioniScreen(onBack = { navController.popBackStack() }) }
        composable("profilo") {
            ProfiloScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable("placeholder/{id}") { entry ->
            val id = entry.arguments?.getString("id") ?: ""
            val voce = DemoData.menu.firstOrNull { it.id == id }
            PlaceholderScreen(
                titolo = voce?.titolo ?: "didUP Famiglia",
                onBack = { navController.popBackStack() },
            )
        }
    }
}

private fun navigateToDetail(navController: NavHostController, id: String) {
    val route = when (id) {
        "voti_giornalieri", "voti_scrutinio" -> "voti"
        "orario" -> "orario"
        "bacheca" -> "bacheca"
        "compiti" -> "compiti"
        "note" -> "note"
        "tasse" -> "tasse"
        "ricevimento" -> "ricevimento"
        "pagella" -> "pagella"
        "appello" -> "appello"
        "mensa" -> "mensa"
        "comunicazioni" -> "comunicazioni"
        "profilo" -> "profilo"
        else -> "placeholder/$id"
    }
    navController.navigate(route)
}

@Composable
private fun MainTabs(onOpen: (String) -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                bottomTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { padding ->
        when (selectedTab) {
            0 -> PanoramicaScreen(
                onOpen = onOpen,
                onLogoutShortcut = { onOpen("appello") },
            )
            1 -> DiarioScreen(onOpen = onOpen)
            else -> MenuScreen(onOpen = onOpen)
        }
    }
}
