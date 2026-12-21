package com.giordanocaroscio.jordantennis.ui.screens

import com.giordanocaroscio.jordantennis.ui.theme.BorderSoft
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.giordanocaroscio.jordantennis.data.Course
import com.giordanocaroscio.jordantennis.data.Game
import com.giordanocaroscio.jordantennis.data.Place
import com.giordanocaroscio.jordantennis.data.Player
import com.giordanocaroscio.jordantennis.ui.DarkCard
import com.giordanocaroscio.jordantennis.ui.DateOnlyField
import com.giordanocaroscio.jordantennis.ui.DateTimeField
import com.giordanocaroscio.jordantennis.ui.Field
import com.giordanocaroscio.jordantennis.ui.MapChip
import com.giordanocaroscio.jordantennis.ui.Maps
import com.giordanocaroscio.jordantennis.ui.MutedText
import com.giordanocaroscio.jordantennis.ui.ScreenTitle
import com.giordanocaroscio.jordantennis.ui.Segmented
import com.giordanocaroscio.jordantennis.ui.TennisViewModel
import com.giordanocaroscio.jordantennis.ui.TimeField
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BallInk
import com.giordanocaroscio.jordantennis.ui.theme.TextMain
import com.giordanocaroscio.jordantennis.ui.WhatsApp
import com.giordanocaroscio.jordantennis.ui.WhatsAppChip
import com.giordanocaroscio.jordantennis.ui.nowCalendarMillis
import com.giordanocaroscio.jordantennis.ui.toCalendar
import com.giordanocaroscio.jordantennis.ui.toCalendarMillis

val SURFACES = listOf("Terra rossa", "Cemento", "Erba", "Sintetico", "Indoor")

/** Struttura comune: titolo, contenuto scorrevole, Salva ed Elimina. */
@Composable
private fun EditorScaffold(
    title: String,
    contentPadding: PaddingValues,
    canDelete: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit,
) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(contentPadding)) {
        ScreenTitle(title, "Agenda", onBack = onBack)
        DarkCard { content() }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (canDelete) {
                OutlinedButton(onClick = { confirm = true }, modifier = Modifier.weight(1f)) { Text("Elimina", color = Color.White) }
            }
            Button(onClick = onSave, modifier = Modifier.weight(1f)) { Text("Salva", fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(24.dp))
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Eliminare?") },
            text = { Text("L'elemento verrà cancellato definitivamente.") },
            confirmButton = {
                TextButton(onClick = { confirm = false; onDelete() }, colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF8A8A))) { Text("Elimina") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Annulla") } },
        )
    }
}

@Composable
private fun Label(text: String) = Text(text, color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))

@Composable
fun GameEditor(vm: TennisViewModel, id: Long, contentPadding: PaddingValues, onDone: () -> Unit) {
    val places by vm.places.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var original by rememberSaveable { mutableStateOf(false) }
    val defaultStart = nowCalendarMillis().toCalendar().toLocalDate().plusDays(1).atTime(18, 0).toCalendarMillis()
    var dateTime by rememberSaveable { mutableLongStateOf(defaultStart) }
    var placeId by rememberSaveable { mutableStateOf<Long?>(null) }
    var court by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("Singolare") }
    var who by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }
    var outcome by rememberSaveable { mutableStateOf(-1) }
    var notes by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(id) {
        if (id > 0 && !original) vm.game(id)?.let { g ->
            dateTime = g.dateTime; placeId = g.placeId; court = g.court; type = g.type
            who = g.players; result = g.result; outcome = g.outcome; notes = g.notes
        }
        original = true
    }

    EditorScaffold(
        title = if (id > 0) "Partita" else "Nuova partita", contentPadding = contentPadding, canDelete = id > 0,
        onBack = onDone,
        onSave = {
            vm.save(Game(id = id, dateTime = dateTime, placeId = placeId, court = court.trim(), type = type,
                players = who.trim(), result = result.trim(), outcome = outcome, notes = notes.trim()))
            onDone()
        },
        onDelete = { vm.delete(Game(id = id, dateTime = dateTime)); onDone() },
    ) {
        Label("Quando")
        DateTimeField(dateTime) { dateTime = it }
        Label("Tipo")
        Segmented(listOf("Singolare", "Doppio", "Allenamento"), type) { type = it }
        Label("Dove")
        if (places.isEmpty()) MutedText("Aggiungi un luogo nella sezione Luoghi per sceglierlo qui.")
        else ChoiceRow(places.map { it.name }, places.firstOrNull { it.id == placeId }?.name) { n ->
            val p = places.first { it.name == n }
            placeId = if (placeId == p.id) null else p.id
        }
        places.firstOrNull { it.id == placeId }?.let { p ->
            Row(Modifier.padding(vertical = 4.dp)) { MapChip("Mappa di ${p.name}") { Maps.open(context, Maps.query(p)) } }
        }
        Field("Campo (es. 2)", court, { court = it })
        Label("Giocatori")
        if (players.isNotEmpty()) {
            MutedText("Tocca un nome per aggiungerlo")
            ChoiceRow(players.map { it.name }, null) { n ->
                val list = who.split(",").map { it.trim() }.filter { it.isNotBlank() }
                who = if (n in list) (list - n).joinToString(", ") else (list + n).joinToString(", ")
            }
        }
        Field("Con chi", who, { who = it })
        Label("Risultato")
        Segmented(listOf("Da giocare", "Vinta", "Persa"), when (outcome) { 1 -> "Vinta"; 0 -> "Persa"; else -> "Da giocare" }) {
            outcome = when (it) { "Vinta" -> 1; "Persa" -> 0; else -> -1 }
        }
        Field("Punteggio (es. 6-4 6-3)", result, { result = it })
        Field("Note", notes, { notes = it }, singleLine = false)
        if (id > 0) {
            Spacer(Modifier.height(6.dp))
            WhatsAppChip("Invita su WhatsApp") {
                WhatsApp.share(context, WhatsApp.invite(
                    Game(id = id, dateTime = dateTime, placeId = placeId, court = court, type = type, players = who, notes = notes),
                    places.firstOrNull { it.id == placeId },
                ))
            }
        }
    }
}

@Composable
fun PlayerEditor(vm: TennisViewModel, id: Long, contentPadding: PaddingValues, onDone: () -> Unit) {
    var loaded by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(id) {
        if (id > 0 && !loaded) vm.player(id)?.let { name = it.name; phone = it.phone; level = it.level; notes = it.notes }
        loaded = true
    }
    val context = LocalContext.current
    // Scelta di un numero dalla rubrica: Android concede l'accesso solo al contatto scelto, senza permessi
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val uri = res.data?.data ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.query(
                uri, arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                null, null, null,
            )?.use { c ->
                if (c.moveToFirst()) {
                    if (name.isBlank()) name = c.getString(0).orEmpty()
                    phone = c.getString(1).orEmpty()
                    error = false
                }
            }
        }
    }
    EditorScaffold(
        title = if (id > 0) name.ifBlank { "Giocatore" } else "Nuovo giocatore", contentPadding = contentPadding,
        canDelete = id > 0, onBack = onDone,
        onSave = {
            if (name.isBlank()) error = true
            else { vm.save(Player(id, name.trim(), phone.trim(), level.trim(), notes.trim())); onDone() }
        },
        onDelete = { vm.delete(Player(id = id, name = name)); onDone() },
    ) {
        OutlinedButton(
            onClick = { picker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) },
            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
        ) { Text("Scegli dalla rubrica", color = Color.White) }
        Field("Nome", name, { name = it; error = false })
        if (error) Text("Inserisci un nome", color = Color(0xFFFF8A8A))
        Field("Telefono (per WhatsApp)", phone, { phone = it }, phone = true)
        if (WhatsApp.normalize(phone) != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                WhatsAppChip("Scrivi su WhatsApp") { WhatsApp.openChat(context, phone, "Ciao! Ti va una partita a tennis?") }
            }
        }
        Label("Livello")
        ChoiceRow(listOf("Principiante", "Intermedio", "Avanzato", "Agonista"), level) { level = if (level == it) "" else it }
        Field("Note", notes, { notes = it }, singleLine = false)
    }
}

@Composable
fun PlaceEditor(vm: TennisViewModel, id: Long, contentPadding: PaddingValues, onDone: () -> Unit) {
    var loaded by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var surface by rememberSaveable { mutableStateOf(SURFACES.first()) }
    var notes by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(id) {
        if (id > 0 && !loaded) vm.place(id)?.let { name = it.name; address = it.address; surface = it.surface; notes = it.notes }
        loaded = true
    }
    EditorScaffold(
        title = if (id > 0) name.ifBlank { "Luogo" } else "Nuovo luogo", contentPadding = contentPadding,
        canDelete = id > 0, onBack = onDone,
        onSave = {
            if (name.isBlank()) error = true
            else { vm.save(Place(id, name.trim(), address.trim(), surface, notes.trim())); onDone() }
        },
        onDelete = { vm.delete(Place(id = id, name = name)); onDone() },
    ) {
        Field("Nome del circolo o campo", name, { name = it; error = false })
        if (error) Text("Inserisci un nome", color = Color(0xFFFF8A8A))
        Field("Indirizzo (via, numero, città)", address, { address = it })
        if (name.isNotBlank() || address.isNotBlank()) {
            val ctx = LocalContext.current
            Row(Modifier.padding(vertical = 4.dp)) {
                MapChip("Controlla su Google Maps") { Maps.open(ctx, listOf(name, address).filter { it.isNotBlank() }.joinToString(", ")) }
            }
        }
        Label("Superficie")
        ChoiceRow(SURFACES, surface) { surface = it }
        Field("Note (orari, costi, contatti)", notes, { notes = it }, singleLine = false)
    }
}

@Composable
fun CourseEditor(vm: TennisViewModel, id: Long, contentPadding: PaddingValues, onDone: () -> Unit) {
    val places by vm.places.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var loaded by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("Corso di tennis") }
    var days by rememberSaveable { mutableStateOf(listOf<Int>()) }
    var hour by rememberSaveable { mutableStateOf(19) }
    var minute by rememberSaveable { mutableStateOf(0) }
    var duration by rememberSaveable { mutableStateOf(60) }
    var placeId by rememberSaveable { mutableStateOf<Long?>(null) }
    var instructor by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var startDay by rememberSaveable { mutableStateOf<Long?>(java.time.LocalDate.now().toEpochDay()) }
    var endDay by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(id) {
        if (id > 0 && !loaded) vm.course(id)?.let { c ->
            name = c.name; days = c.dayList(); hour = c.hour; minute = c.minute; duration = c.durationMin
            placeId = c.placeId; instructor = c.instructor; notes = c.notes
            startDay = c.startDay; endDay = c.endDay
        }
        loaded = true
    }

    EditorScaffold(
        title = if (id > 0) name.ifBlank { "Corso" } else "Nuovo corso", contentPadding = contentPadding,
        canDelete = id > 0, onBack = onDone,
        onSave = {
            error = when {
                name.isBlank() -> "Inserisci il nome del corso"
                days.isEmpty() -> "Scegli almeno un giorno"
                startDay != null && endDay != null && endDay!! < startDay!! -> "La fine del periodo è prima dell'inizio"
                else -> null
            }
            if (error == null) {
                vm.save(Course(id, name.trim(), placeId, instructor.trim(), days.sorted().joinToString(","), hour, minute, duration, notes.trim(), startDay, endDay))
                onDone()
            }
        },
        onDelete = { vm.delete(Course(id = id, name = name)); onDone() },
    ) {
        Field("Nome (es. Corso adulti, Allenamento)", name, { name = it; error = null })
        MutedText("Quando cambi giorni o maestri, chiudi il periodo vecchio con la data di fine e creane uno nuovo: così il percorso conta tutte le lezioni.")
        Label("Giorni")
        // Giorni come cerchi: pieni quando scelti
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            DAY_SHORT.forEachIndexed { i, d ->
                val day = i + 1
                val on = day in days
                Box(
                    Modifier.size(38.dp).clip(CircleShape)
                        .background(if (on) Ball else Color.Transparent)
                        .border(1.dp, if (on) Ball else BorderSoft, CircleShape)
                        .clickable { days = if (on) days - day else days + day; error = null },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(d.take(2), color = if (on) BallInk else TextMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        Label("Ora di inizio")
        TimeField(hour, minute) { h, m -> hour = h; minute = m }
        Label("Durata")
        ChoiceRow(listOf("60 min", "90 min", "120 min"), "$duration min") { duration = it.removeSuffix(" min").toInt() }
        Label("Dove")
        if (places.isEmpty()) MutedText("Aggiungi il circolo nella sezione Luoghi per sceglierlo qui.")
        else ChoiceRow(places.map { it.name }, places.firstOrNull { it.id == placeId }?.name) { n ->
            val p = places.first { it.name == n }
            placeId = if (placeId == p.id) null else p.id
        }
        places.firstOrNull { it.id == placeId }?.let { p ->
            Row(Modifier.padding(vertical = 4.dp)) { MapChip("Mappa di ${p.name}") { Maps.open(context, Maps.query(p)) } }
        }
        Field("Maestro o istruttore", instructor, { instructor = it })
        MutedText("Se hai più maestri, crea un periodo per ognuno (es. martedì con Paolo, giovedì con Marco).")
        Label("Periodo: dal")
        DateOnlyField(startDay?.let { java.time.LocalDate.ofEpochDay(it) }, "Scegli la data") { startDay = it?.toEpochDay(); error = null }
        Label("Fino al")
        DateOnlyField(endDay?.let { java.time.LocalDate.ofEpochDay(it) }, "In corso") { endDay = it?.toEpochDay(); error = null }
        Field("Note (livello, cosa portare)", notes, { notes = it }, singleLine = false)
        MutedText(
            if (vm.remindersOn) "Promemoria attivo: riceverai un avviso prima di ogni lezione."
            else "Per ricevere un avviso prima di ogni lezione attiva i promemoria dalla campanella in alto."
        )
        error?.let { Text(it, color = Color(0xFFE09A86), modifier = Modifier.padding(top = 6.dp)) }
    }
}
