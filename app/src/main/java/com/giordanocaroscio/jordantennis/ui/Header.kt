package com.giordanocaroscio.jordantennis.ui

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.Info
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
            HeaderButton(Icons.Filled.Refresh, "Ricarica", onRefresh)
            HeaderButton(
                if (vm.remindersOn) Icons.Filled.Notifications else Icons.Outlined.Notifications, "Notifiche",
            ) { showNotif = true }
            HeaderButton(Icons.Outlined.Info, "Informazioni") { showInfo = true }
        }
        HorizontalDivider(color = Line)
    }
    if (showInfo) InfoDialog { showInfo = false }
    if (showNotif) NotificationsDialog(vm) { showNotif = false }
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
            Image(painterResource(R.drawable.ic_y_logo), null, Modifier.size(64.dp))
        },
        title = { Text("YouTennis", fontWeight = FontWeight.Medium, fontSize = 24.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoRow("Versione", version)
                InfoRow("Autore", AUTHOR)
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Text("Classifiche, risultati e tabelloni ufficiali ATP e WTA, più un'agenda per partite, corsi e allenamenti con gli amici.")
                Text(
                    "Classifica e Incontri mostrano i siti ufficiali atptour.com e wtatennis.com. " +
                        "I dati dell'agenda restano solo su questo telefono.",
                    fontSize = 12.sp, color = Color(0xB3FFFFFF),
                )
                Spacer(Modifier.height(2.dp))
                Text("© 2026 $AUTHOR", fontSize = 12.sp, color = Color(0xB3FFFFFF))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Chiudi") } },
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(label, color = Color(0xB3FFFFFF), modifier = Modifier.width(80.dp))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
