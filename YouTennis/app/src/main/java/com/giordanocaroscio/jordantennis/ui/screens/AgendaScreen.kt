package com.giordanocaroscio.jordantennis.ui.screens

import com.giordanocaroscio.jordantennis.ui.theme.FillSoft
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.giordanocaroscio.jordantennis.data.Course
import com.giordanocaroscio.jordantennis.data.Game
import com.giordanocaroscio.jordantennis.data.Place
import com.giordanocaroscio.jordantennis.data.LessonChange
import com.giordanocaroscio.jordantennis.data.LessonStatus
import com.giordanocaroscio.jordantennis.data.Lessons
import com.giordanocaroscio.jordantennis.data.Occurrence
import com.giordanocaroscio.jordantennis.ui.ActionChip
import com.giordanocaroscio.jordantennis.ui.ChoicePill
import com.giordanocaroscio.jordantennis.ui.DarkCard
import com.giordanocaroscio.jordantennis.ui.MapChip
import com.giordanocaroscio.jordantennis.ui.Maps
import com.giordanocaroscio.jordantennis.ui.MutedText
import com.giordanocaroscio.jordantennis.ui.ScreenTitle
import com.giordanocaroscio.jordantennis.ui.Segmented
import com.giordanocaroscio.jordantennis.ui.TennisViewModel
import com.giordanocaroscio.jordantennis.ui.WhatsApp
import com.giordanocaroscio.jordantennis.ui.WhatsAppChip
import com.giordanocaroscio.jordantennis.ui.WhatsAppGroupCard
import com.giordanocaroscio.jordantennis.ui.formatDayTime
import com.giordanocaroscio.jordantennis.ui.nowCalendarMillis
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BallInk
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import com.giordanocaroscio.jordantennis.ui.theme.TextMain
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class AgendaTab(val label: String) { GAMES("Partite"), COURSE("Corso"), PLAYERS("Giocatori"), PLACES("Luoghi") }

val DAY_SHORT = listOf("Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom")

@Composable
fun AgendaScreen(
    vm: TennisViewModel,
    contentPadding: PaddingValues,
    openGame: (Long) -> Unit,
    openPlayer: (Long) -> Unit,
    openPlace: (Long) -> Unit,
    openCourse: (Long) -> Unit,
    openPath: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(AgendaTab.GAMES) }
    val games by vm.games.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()
    val places by vm.places.collectAsStateWithLifecycle()
    val courses by vm.courses.collectAsStateWithLifecycle()
    val lessonChanges by vm.lessonChanges.collectAsStateWithLifecycle()
    val placeById = places.associateBy { it.id }
    val context = LocalContext.current
    val now = nowCalendarMillis() - 2 * 60 * 60 * 1000 // una partita resta "prossima" fino a 2 ore dopo l'inizio

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
            item {
                ScreenTitle("Agenda", "")
                Segmented(AgendaTab.entries.map { it.label }, tab.label) { l -> tab = AgendaTab.entries.first { it.label == l } }
                Spacer(Modifier.height(10.dp))
            }
            when (tab) {
                AgendaTab.GAMES -> {
                    val next = games.filter { it.dateTime >= now }.sortedBy { it.dateTime }
                    val past = games.filter { it.dateTime < now }
                    if (games.isEmpty()) item { Empty("Nessuna partita in programma. Aggiungine una con il pulsante +.") }
                    if (next.isNotEmpty()) item { Section("Prossime") }
                    items(next, key = { "n${it.id}" }) { GameCard(it, placeById[it.placeId]) { openGame(it.id) } }
                    if (past.isNotEmpty()) item { Section("Giocate") }
                    items(past, key = { "p${it.id}" }) { GameCard(it, placeById[it.placeId]) { openGame(it.id) } }
                    item { Spacer(Modifier.height(8.dp)); WhatsAppGroupCard(vm.whatsappGroup, vm::saveWhatsappGroup) }
                }
                AgendaTab.COURSE -> {
                    item { PathSummaryCard(vm, courses, openPath) }
                    if (courses.isEmpty()) item {
                        Empty("Aggiungi il tuo corso o i tuoi allenamenti: giorni, orario e luogo. Riceverai il promemoria prima di ogni lezione.")
                    }
                    val ordered = courses.sortedWith(compareByDescending<Course> { it.isActive() }.thenByDescending { it.startDay ?: 0L })
                    if (courses.isNotEmpty()) item { Section("Periodi del corso") }
                    items(ordered, key = { "c${it.id}" }) { c -> CourseCard(vm, c, placeById[c.placeId], lessonChanges) { openCourse(c.id) } }
                }
                AgendaTab.PLAYERS -> {
                    if (players.isEmpty()) item { Empty("Aggiungi i giocatori del gruppo con il pulsante +.") }
                    items(players, key = { it.id }) { p ->
                        DarkCard(onClick = { openPlayer(p.id) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(p.name, color = TextMain, fontWeight = FontWeight.Medium)
                                    val info = listOf(p.level, p.phone).filter { it.isNotBlank() }.joinToString(" · ")
                                    if (info.isNotBlank()) MutedText(info)
                                }
                                if (WhatsApp.normalize(p.phone) != null) {
                                    WhatsAppChip("Chat") { WhatsApp.openChat(context, p.phone) }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)); WhatsAppGroupCard(vm.whatsappGroup, vm::saveWhatsappGroup) }
                }
                AgendaTab.PLACES -> {
                    if (places.isEmpty()) item { Empty("Aggiungi circoli e campi con il pulsante +.") }
                    items(places, key = { it.id }) { p ->
                        DarkCard(onClick = { openPlace(p.id) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, color = TextMain, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                Tag(p.surface)
                            }
                            if (p.address.isNotBlank()) MutedText(p.address)
                            Spacer(Modifier.height(10.dp))
                            MapChip("Apri in Google Maps") { Maps.open(context, Maps.query(p)) }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = {
                when (tab) {
                    AgendaTab.GAMES -> openGame(0)
                    AgendaTab.COURSE -> openCourse(0)
                    AgendaTab.PLAYERS -> openPlayer(0)
                    AgendaTab.PLACES -> openPlace(0)
                }
            },
            containerColor = Ball, contentColor = BallInk, shape = RoundedCornerShape(16.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(contentPadding).padding(end = 4.dp, bottom = 8.dp),
        ) { Icon(Icons.Filled.Add, "Aggiungi") }
    }
}

@Composable
private fun Section(text: String) = Text(
    text.uppercase(), color = Muted, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 1.5.sp,
    modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 4.dp),
)

@Composable
private fun Empty(text: String) = DarkCard { Text(text, color = Muted) }

/** Etichetta sobria. filled = evidenziata (es. "Vinta"). */
@Composable
fun Tag(text: String, filled: Boolean = false) = Text(
    text, color = if (filled) BallInk else Ball, fontSize = 11.sp, fontWeight = FontWeight.Medium,
    modifier = Modifier.clip(RoundedCornerShape(5.dp))
        .background(if (filled) Ball else FillSoft)
        .padding(horizontal = 8.dp, vertical = 2.dp),
)

@Composable
fun Pill(text: String, on: Boolean = false) = Tag(text, on)

@Composable
private fun InfoLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
        Icon(icon, null, tint = Muted, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun GameCard(g: Game, place: Place?, onClick: () -> Unit) {
    DarkCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(g.dateTime.formatDayTime(), color = TextMain, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            when (g.outcome) {
                1 -> Tag("Vinta", filled = true)
                0 -> Tag("Persa")
                else -> Tag(g.type)
            }
        }
        val where = listOfNotNull(place?.name, g.court.takeIf { it.isNotBlank() }?.let { "campo $it" }).joinToString(", ")
        if (where.isNotBlank()) InfoLine(Icons.Outlined.Place, where)
        if (g.players.isNotBlank()) InfoLine(Icons.Outlined.Person, g.players)
        if (g.result.isNotBlank()) Text(g.result, color = TextMain, modifier = Modifier.padding(top = 4.dp))
        val context = LocalContext.current
        val hasMap = place != null && Maps.query(place).isNotBlank()
        if (g.outcome == -1 || hasMap) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (g.outcome == -1) WhatsAppChip("Invita") { WhatsApp.share(context, WhatsApp.invite(g, place)) }
                if (hasMap) MapChip { Maps.open(context, Maps.query(place!!)) }
            }
        }
    }
}

@Composable
private fun CourseCard(vm: TennisViewModel, c: Course, place: Place?, changes: List<LessonChange>, onClick: () -> Unit) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf<Occurrence?>(null) }
    var addExtra by remember { mutableStateOf(false) }
    val toRecover = Lessons.toRecover(c, changes)
    DarkCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(c.name, color = TextMain, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Tag("${c.durationMin} min")
        }
        val days = c.dayList().joinToString(" · ") { DAY_SHORT[it - 1] }
        val end = java.time.LocalTime.of(c.hour, c.minute).plusMinutes(c.durationMin.toLong())
        Text(
            "${days.ifBlank { "Nessun giorno" }}  ·  %02d:%02d–%02d:%02d".format(c.hour, c.minute, end.hour, end.minute),
            color = Ball, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp),
        )
        place?.let { InfoLine(Icons.Outlined.Place, it.name) }
        if (c.instructor.isNotBlank()) InfoLine(Icons.Outlined.Person, "Maestro: ${c.instructor}")
        val fmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ITALIAN)
        val period = when {
            c.start() == null && c.end() == null -> null
            c.end() == null -> "Dal ${c.start()!!.format(fmt)} · in corso"
            else -> "${c.start()?.format(fmt) ?: "?"} – ${c.end()!!.format(fmt)}" + if (!c.isActive()) " · concluso" else ""
        }
        if (period != null) Text(period, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))

        val upcoming = Lessons.upcoming(c, changes)
        if (upcoming.isNotEmpty()) {
            Text(
                "PROSSIME LEZIONI", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp,
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
            )
            upcoming.forEach { o ->
                Row(
                    Modifier.fillMaxWidth().clickable { editing = o }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val off = !o.counts
                    Text(
                        o.label(), color = if (off) Muted else TextMain, fontSize = 13.sp,
                        textDecoration = if (off) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                        modifier = Modifier.weight(1f),
                    )
                    if (o.status != LessonStatus.NORMAL) Tag(o.status.label, filled = o.status == LessonStatus.EXTRA)
                    else Text("Modifica", color = Ball, fontSize = 12.sp)
                }
            }
        }
        if (toRecover > 0) {
            Text("Assenze da recuperare: $toRecover", color = Ball, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (c.isActive()) ActionChip(Icons.Filled.Add, "Recupero / extra") { addExtra = true }
            if (place != null && Maps.query(place).isNotBlank()) MapChip { Maps.open(context, Maps.query(place)) }
        }
    }
    editing?.let { LessonDialog(vm, it) { editing = null } }
    if (addExtra) ExtraLessonDialog(vm, c, toRecover) { addExtra = false }
}

/** Fila di scelte scorrevole in orizzontale, a pillole. */
@Composable
fun ChoiceRow(options: List<String>, selected: String?, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { o -> ChoicePill(o, o == selected) { onSelect(o) } }
    }
}
