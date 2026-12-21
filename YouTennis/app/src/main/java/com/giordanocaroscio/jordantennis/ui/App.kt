package com.giordanocaroscio.jordantennis.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.giordanocaroscio.jordantennis.ui.screens.AgendaScreen
import com.giordanocaroscio.jordantennis.ui.screens.CourseEditor
import com.giordanocaroscio.jordantennis.ui.screens.GameEditor
import com.giordanocaroscio.jordantennis.ui.screens.PathScreen
import com.giordanocaroscio.jordantennis.ui.screens.MatchesScreen
import com.giordanocaroscio.jordantennis.ui.screens.PlaceEditor
import com.giordanocaroscio.jordantennis.ui.screens.PlayerEditor
import com.giordanocaroscio.jordantennis.ui.screens.RankingScreen
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BallInk
import com.giordanocaroscio.jordantennis.ui.theme.Court
import com.giordanocaroscio.jordantennis.ui.theme.CourtBackground
import com.giordanocaroscio.jordantennis.ui.theme.NavDark
import com.giordanocaroscio.jordantennis.ui.theme.Line
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import androidx.compose.material3.HorizontalDivider

private data class Tab(val route: String, val label: String, val icon: ImageVector, val court: Court)

private val tabs = listOf(
    Tab("classifica", "Classifica", Icons.Filled.Star, Court.CLAY),
    Tab("incontri", "Incontri", Icons.AutoMirrored.Filled.List, Court.HARD),
    Tab("agenda", "Agenda", Icons.Filled.DateRange, Court.GRASS),
)

/** Sfondo per ogni schermata: terra rossa, cemento, erba. */
private fun courtFor(route: String?): Court = when {
    route == null -> Court.CLAY
    route.startsWith("incontri") -> Court.HARD
    route.startsWith("agenda") || route.startsWith("partita") || route.startsWith("giocatore") || route.startsWith("luogo") || route.startsWith("corso") || route.startsWith("percorso") -> Court.GRASS
    else -> Court.CLAY
}

@Composable
fun TennisApp(vm: TennisViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = tabs.any { it.route == route }
    val context = LocalContext.current

    val status = WindowInsets.statusBars.asPaddingValues()
    val navBars = WindowInsets.navigationBars.asPaddingValues()
    val pad = PaddingValues(
        start = 14.dp, end = 14.dp,
        top = status.calculateTopPadding() + if (showBar) 66.dp else 0.dp,
        bottom = navBars.calculateBottomPadding() + if (showBar) 86.dp else 16.dp,
    )

    Box(Modifier.fillMaxSize()) {
        CourtBackground(courtFor(route), Modifier.fillMaxSize())

        NavHost(nav, startDestination = "classifica", modifier = Modifier.fillMaxSize()) {
            composable("classifica") { RankingScreen(pad, vm.refreshTick) }
            composable("incontri") { MatchesScreen(pad, vm.refreshTick, vm.favorites) }
            composable("agenda") {
                AgendaScreen(
                    vm, pad,
                    openGame = { nav.navigate("partita/$it") },
                    openPlayer = { nav.navigate("giocatore/$it") },
                    openPlace = { nav.navigate("luogo/$it") },
                    openCourse = { nav.navigate("corso/$it") },
                    openPath = { nav.navigate("percorso") },
                )
            }
            composable("partita/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                GameEditor(vm, e.arguments?.getLong("id") ?: 0, pad) { nav.popBackStack() }
            }
            composable("giocatore/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                PlayerEditor(vm, e.arguments?.getLong("id") ?: 0, pad) { nav.popBackStack() }
            }
            composable("percorso") { PathScreen(vm, pad) { nav.popBackStack() } }
            composable("corso/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                CourseEditor(vm, e.arguments?.getLong("id") ?: 0, pad) { nav.popBackStack() }
            }
            composable("luogo/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                PlaceEditor(vm, e.arguments?.getLong("id") ?: 0, pad) { nav.popBackStack() }
            }
        }

        // Intestazione con logo, nome e palline (ricarica e info) sulle tre schermate principali
        AnimatedVisibility(
            visible = showBar,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars),
        ) {
            AppHeader(vm, onRefresh = {
                vm.refresh()
                Toast.makeText(context, "Aggiornato", Toast.LENGTH_SHORT).show()
            })
        }

        AnimatedVisibility(
            visible = showBar,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            FloatingBar(route) { t ->
                nav.navigate(t.route) {
                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }
}

@Composable
private fun FloatingBar(route: String?, onSelect: (Tab) -> Unit) {
    // Barra in basso sobria: a tutta larghezza, voce attiva in crema
    Column(Modifier.fillMaxWidth().background(NavDark)) {
        HorizontalDivider(color = Line)
        Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(vertical = 6.dp)) {
            tabs.forEach { t ->
                val on = t.route == route
                // Voce attiva: icona su una "pillola" crema piena, etichetta in grassetto
                val pill by animateColorAsState(if (on) Ball else Color.Transparent, label = "pill")
                Column(
                    Modifier.weight(1f).clickable { onSelect(t) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.size(width = 60.dp, height = 32.dp).clip(RoundedCornerShape(16.dp)).background(pill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(t.icon, contentDescription = null, tint = if (on) BallInk else Muted)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        t.label, fontSize = 12.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        color = if (on) Ball else Muted,
                    )
                }
            }
        }
    }
}
