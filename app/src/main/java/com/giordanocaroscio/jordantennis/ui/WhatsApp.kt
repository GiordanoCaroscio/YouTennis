package com.giordanocaroscio.jordantennis.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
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
import com.giordanocaroscio.jordantennis.data.Game
import com.giordanocaroscio.jordantennis.data.Place
import com.giordanocaroscio.jordantennis.ui.theme.WhatsGreen

/**
 * WhatsApp non permette ad altre app di creare chat o gruppi.
 * Qui apriamo le chat esistenti e prepariamo i messaggi: l'invio resta sempre a te, dentro WhatsApp.
 */
object WhatsApp {
    /** Numero in formato internazionale senza "+" (es. 393331234567). Numeri italiani senza prefisso: aggiunge 39. */
    fun normalize(raw: String): String? {
        val t = raw.trim()
        var digits = t.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        if (t.startsWith("00")) digits = digits.drop(2)
        else if (!t.startsWith("+") && digits.length in 9..10 && (digits.startsWith("3") || digits.startsWith("0"))) digits = "39$digits"
        return digits.takeIf { it.length >= 8 }
    }

    fun openChat(context: Context, phone: String, text: String? = null) {
        val num = normalize(phone) ?: return toast(context, "Numero non valido")
        val url = "https://wa.me/$num" + (text?.let { "?text=" + Uri.encode(it) } ?: "")
        open(context, Uri.parse(url))
    }

    /** Apre WhatsApp con il messaggio pronto: scegli tu il gruppo o la persona. */
    fun share(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        try {
            context.startActivity(Intent(send).setPackage("com.whatsapp"))
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent.createChooser(send, "Invia invito"))
        }
    }

    fun openGroup(context: Context, link: String) {
        val url = if (link.startsWith("http")) link else "https://$link"
        open(context, Uri.parse(url))
    }

    fun isGroupLink(link: String) = link.contains("chat.whatsapp.com/")

    fun invite(game: Game, place: Place?): String = buildString {
        appendLine("${game.type} di tennis")
        appendLine("Quando: ${game.dateTime.formatDayTime()}")
        val where = listOfNotNull(place?.name, game.court.takeIf { it.isNotBlank() }?.let { "campo $it" }).joinToString(", ")
        if (where.isNotBlank()) appendLine("Dove: $where" + (place?.address?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""))
        if (game.players.isNotBlank()) appendLine("Con: ${game.players}")
        if (game.notes.isNotBlank()) appendLine("Note: ${game.notes}")
        append("Ci sei?")
    }

    private fun open(context: Context, uri: Uri) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            toast(context, "WhatsApp non è installato")
        }
    }

    private fun toast(context: Context, msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}

/** Pulsante WhatsApp, nello stesso stile sobrio degli altri. */
@Composable
fun WhatsAppChip(text: String, onClick: () -> Unit) =
    ActionChip(Icons.AutoMirrored.Filled.Send, text, onClick)

/** Scheda del gruppo WhatsApp del tennis, in cima all'Agenda. */
@Composable
fun WhatsAppGroupCard(link: String, onSave: (String) -> Unit) {
    val context = LocalContext.current
    var edit by remember { mutableStateOf(false) }
    DarkCard {
        Text("Gruppo WhatsApp", color = Color.White, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        if (WhatsApp.isGroupLink(link)) {
            MutedText("Per parlare solo di tennis e fissare le partite.")
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                WhatsAppChip("Apri il gruppo") { WhatsApp.openGroup(context, link) }
                Spacer(Modifier.width(12.dp))
                Text("Cambia", color = Color(0xB3FFFFFF), fontSize = 12.sp, modifier = Modifier.clickable { edit = true })
            }
        } else {
            MutedText("Crea un gruppo in WhatsApp, poi collegalo qui con il suo link d'invito.")
            Spacer(Modifier.height(8.dp))
            WhatsAppChip("Collega il gruppo") { edit = true }
        }
    }
    if (edit) {
        var value by remember { mutableStateOf(link) }
        var error by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { edit = false },
            title = { Text("Collega il gruppo") },
            text = {
                Column {
                    Text("In WhatsApp apri il gruppo → tocca il nome → Invita tramite link → Copia link. Poi incollalo qui.")
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value, { value = it; error = false }, singleLine = true,
                        label = { Text("chat.whatsapp.com/…") }, isError = error)
                    if (error) Text("Il link deve contenere chat.whatsapp.com/", color = Color(0xFFFF8A8A), fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (value.isBlank() || WhatsApp.isGroupLink(value)) { onSave(value); edit = false } else error = true
                }) { Text("Salva") }
            },
            dismissButton = { TextButton(onClick = { edit = false }) { Text("Annulla") } },
        )
    }
}
