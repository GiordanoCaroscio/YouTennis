package com.giordanocaroscio.jordantennis.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BorderSoft
import com.giordanocaroscio.jordantennis.ui.theme.CourtTheme
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import com.giordanocaroscio.jordantennis.ui.theme.ThemeState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.rotate
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giordanocaroscio.jordantennis.R
import com.giordanocaroscio.jordantennis.ui.theme.Bg
import com.giordanocaroscio.jordantennis.ui.theme.Line
import com.giordanocaroscio.jordantennis.ui.theme.TextMain

const val AUTHOR = "Giordano Caroscio"

/** Intestazione: logo e nome a sinistra; ricarica, notifiche e informazioni a destra. */
@Composable
fun AppHeader(vm: TennisViewModel, onRefresh: () -> Unit, modifier: Modifier = Modifier) {
    var showInfo by remember { mutableStateOf(false) }
    var showNotif by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().background(Bg)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Wordmark(height = 32.dp, fontSize = 19.sp)
            Spacer(Modifier.weight(1f))
            RefreshButton(onRefresh)
            HeaderButton(
                if (vm.remindersOn) Icons.Filled.Notifications else Icons.Outlined.Notifications, "Notifiche",
            ) { showNotif = true }
            HeaderButton(Icons.Outlined.Settings, "Impostazioni") { showInfo = true }
        }
        HorizontalDivider(color = Line)
    }
    if (showInfo) InfoDialog { showInfo = false }
    if (showNotif) NotificationsDialog(vm) { showNotif = false }
}

/** Ricarica: la freccia circolare fa un giro completo a ogni tocco. */
@Composable
private fun RefreshButton(onRefresh: () -> Unit) {
    val angle = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    IconButton(
        onClick = {
            onRefresh()
            scope.launch {
                angle.snapTo(0f)
                angle.animateTo(360f, tween(700, easing = FastOutSlowInEasing))
            }
        },
        modifier = Modifier.size(42.dp),
    ) {
        Icon(
            Icons.Filled.Refresh, contentDescription = "Ricarica", tint = TextMain,
            modifier = Modifier.size(22.dp).rotate(angle.value),
        )
    }
}

@Composable
private fun HeaderButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(42.dp)) {
        Icon(icon, contentDescription = label, tint = TextMain, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun InfoDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Image(painterResource(R.drawable.ic_y_logo), null, Modifier.size(56.dp))
        },
        title = { Text("Impostazioni", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Campo", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CourtTheme.entries.forEach { ct -> ThemeSwatch(ct, ThemeState.current.value == ct, Modifier.weight(1f)) { ThemeState.set(context, ct) } }
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp))
                Text("YouTennis", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                InfoRow("Versione", version)
                InfoRow("Autore", AUTHOR)
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Text("Classifiche, risultati e tabelloni ufficiali ATP e WTA, più un'agenda per partite, corsi e allenamenti con gli amici.")
                Text(
                    "Classifica e Incontri mostrano i siti ufficiali atptour.com e wtatennis.com. " +
                        "I dati dell'agenda restano solo su questo telefono.",
                    fontSize = 12.sp, color = Muted,
                )
                Spacer(Modifier.height(2.dp))
                Text("© 2026 $AUTHOR", fontSize = 12.sp, color = Muted)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Chiudi") } },
    )
}

/** Anteprima di un campo: colore, righe bianche e nome; quello scelto ha il bordo giallo. */
@Composable
private fun ThemeSwatch(ct: CourtTheme, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(ct.top, ct.bottom)))
                .border(if (on) 3.dp else 1.dp, if (on) Ball else BorderSoft, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                val st = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                drawRect(Color.White.copy(alpha = 0.7f), style = st)
                drawLine(Color.White.copy(alpha = 0.9f), androidx.compose.ui.geometry.Offset(0f, size.height / 2),
                    androidx.compose.ui.geometry.Offset(size.width, size.height / 2), strokeWidth = 2.dp.toPx())
                drawLine(Color.White.copy(alpha = 0.7f), androidx.compose.ui.geometry.Offset(size.width / 2, size.height * 0.25f),
                    androidx.compose.ui.geometry.Offset(size.width / 2, size.height * 0.75f), strokeWidth = 1.5.dp.toPx())
            }
            if (on) Icon(Icons.Filled.Check, null, tint = Ball, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(ct.label, fontSize = 12.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, color = if (on) Ball else TextMain)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(label, color = Muted, modifier = Modifier.width(80.dp))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
