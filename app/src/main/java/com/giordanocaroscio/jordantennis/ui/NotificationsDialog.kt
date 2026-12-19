package com.giordanocaroscio.jordantennis.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giordanocaroscio.jordantennis.data.Access
import com.giordanocaroscio.jordantennis.data.NotificationSettings
import com.giordanocaroscio.jordantennis.data.Reminders
import com.giordanocaroscio.jordantennis.data.TvGuide
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BallInk

@Composable
private fun SectionTitle(text: String) =
    Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))

@Composable
fun Chip(text: String, on: Boolean, onClick: () -> Unit) = Text(
    text, color = if (on) BallInk else Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(if (on) Ball else Color(0x1FE8DCC4))
        .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 7.dp),
)

/** Pop-up della pallina con la campanella: promemoria, anticipo, giocatori preferiti, guida TV. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationsDialog(vm: TennisViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var newFav by remember { mutableStateOf("") }
    var showTv by remember { mutableStateOf(false) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setReminders(granted)
        if (!granted) Toast.makeText(context, "Senza permesso le notifiche non possono arrivare", Toast.LENGTH_LONG).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notifiche") },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                // Promemoria delle partite in agenda
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Promemoria", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Un avviso prima di ogni partita e lezione del corso", fontSize = 12.sp, color = Color(0xB3FFFFFF))
                    }
                    Switch(
                        checked = vm.remindersOn,
                        onCheckedChange = { on ->
                            if (on && Build.VERSION.SDK_INT >= 33 && !Reminders.canNotify(context)) {
                                askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else vm.setReminders(on)
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = Ball, checkedThumbColor = BallInk),
                    )
                }
                if (vm.remindersOn) {
                    SectionTitle("Quanto prima")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        NotificationSettings.LEADS.forEach { (min, label) -> Chip(label, vm.leadMinutes == min) { vm.setLead(min) } }
                    }
                }

                HorizontalDivider(Modifier.padding(top = 14.dp))
                SectionTitle("Giocatori preferiti")
                Text(
                    "In Incontri trovi i loro nomi in alto: toccandoli vengono evidenziati nella pagina ufficiale, così vedi subito quando giocano e i risultati.",
                    fontSize = 12.sp, color = Color(0xB3FFFFFF),
                )
                Spacer(Modifier.height(8.dp))
                if (vm.favorites.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        vm.favorites.forEach { f -> Chip("$f  ×", on = true) { vm.removeFavorite(f) } }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(newFav, { newFav = it }, singleLine = true, label = { Text("Cognome, es. Rossi") },
                        modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { vm.addFavorite(newFav); newFav = "" }) { Text("Aggiungi") }
                }
                Text(
                    "Avvisi automatici su orari e risultati dei preferiti richiedono un servizio dati a pagamento: con le pagine ufficiali non sono possibili.",
                    fontSize = 11.sp, color = Color(0x99FFFFFF), modifier = Modifier.padding(top = 6.dp),
                )

                HorizontalDivider(Modifier.padding(top = 14.dp))
                SectionTitle("In TV: in chiaro o a pagamento")
                Text("In Incontri, sopra la pagina ufficiale, compare dove vedere il torneo che stai guardando.",
                    fontSize = 12.sp, color = Color(0xB3FFFFFF))
                TextButton(onClick = { showTv = true }) { Text("Apri la guida TV") }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fatto") } },
    )
    if (showTv) TvGuideDialog { showTv = false }
}

fun Access.color(): Color = when (this) {
    Access.FREE -> Color(0xFF7CF29A)
    Access.MIXED -> Ball
    Access.PAY -> Color(0xFFFFB08A)
}

@Composable
fun TvGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dove vederlo in TV") },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                TvGuide.entries.forEach { e ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(e.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(
                                e.access.label, color = Color(0xFF1A1A1A), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(e.access.color())
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Text(e.channels, fontSize = 13.sp)
                        if (e.note.isNotBlank()) Text(e.note, fontSize = 11.sp, color = Color(0xB3FFFFFF))
                    }
                }
                Text("Guida aggiornata a ${TvGuide.UPDATED}: i diritti possono cambiare.",
                    fontSize = 11.sp, color = Color(0x99FFFFFF), modifier = Modifier.padding(top = 8.dp))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Chiudi") } },
    )
}
