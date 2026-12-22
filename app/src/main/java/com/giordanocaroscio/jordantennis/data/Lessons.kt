package com.giordanocaroscio.jordantennis.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

enum class LessonStatus(val label: String) {
    NORMAL("Prevista"), MOVED("Spostata"), ABSENT("Assente"), CANCELLED("Annullata"), EXTRA("Recupero / extra")
}

/** Una lezione concreta: giorno e ora effettivi, con le eventuali eccezioni applicate. */
data class Occurrence(
    val course: Course,
    val date: LocalDate,
    val hour: Int,
    val minute: Int,
    val status: LessonStatus,
    val originalDay: LocalDate?,   // giorno previsto in origine (null per recuperi/extra)
    val change: LessonChange?,
) {
    val counts: Boolean get() = status == LessonStatus.NORMAL || status == LessonStatus.MOVED || status == LessonStatus.EXTRA
    fun start(): ZonedDateTime = LocalDateTime.of(date, java.time.LocalTime.of(hour, minute)).atZone(ZoneId.systemDefault())
}

object Lessons {
    /** Tutte le lezioni del corso tra due date, con spostamenti, assenze, annullamenti e recuperi. */
    fun occurrences(c: Course, changes: List<LessonChange>, from: LocalDate, to: LocalDate): List<Occurrence> {
        val mine = changes.filter { it.courseId == c.id }
        val byOriginal = mine.filter { it.originalDay != null }.associateBy { it.originalDay!! }
        val out = mutableListOf<Occurrence>()
        val days = c.dayList()
        var d = from
        while (!d.isAfter(to)) {
            if (d.dayOfWeek.value in days && c.isActive(d)) {
                val ch = byOriginal[d.toEpochDay()]
                when (ch?.kind) {
                    null -> out += Occurrence(c, d, c.hour, c.minute, LessonStatus.NORMAL, d, null)
                    "ABSENT" -> out += Occurrence(c, d, c.hour, c.minute, LessonStatus.ABSENT, d, ch)
                    "CANCELLED" -> out += Occurrence(c, d, c.hour, c.minute, LessonStatus.CANCELLED, d, ch)
                    else -> Unit // MOVED: compare nel nuovo giorno, qui sotto
                }
            }
            d = d.plusDays(1)
        }
        mine.filter { (it.kind == "MOVED" || it.kind == "EXTRA") && it.newDay != null }.forEach { ch ->
            val nd = LocalDate.ofEpochDay(ch.newDay!!)
            if (!nd.isBefore(from) && !nd.isAfter(to)) {
                out += Occurrence(
                    c, nd, ch.newHour ?: c.hour, ch.newMinute ?: c.minute,
                    if (ch.kind == "MOVED") LessonStatus.MOVED else LessonStatus.EXTRA,
                    ch.originalDay?.let { LocalDate.ofEpochDay(it) }, ch,
                )
            }
        }
        return out.sortedWith(compareBy({ it.date }, { it.hour }, { it.minute }))
    }

    /** Prossime lezioni da oggi (comprese assenze e annullate, per poterle vedere e modificare). */
    fun upcoming(c: Course, changes: List<LessonChange>, count: Int = 3): List<Occurrence> {
        val now = ZonedDateTime.now()
        return occurrences(c, changes, LocalDate.now(), LocalDate.now().plusDays(35))
            .filter { it.start().plusMinutes(c.durationMin.toLong()).isAfter(now) }
            .take(count)
    }

    /** Prossima lezione vera (non assente né annullata) a cui mandare il promemoria. */
    fun nextForReminder(c: Course, changes: List<LessonChange>, leadMinutes: Int): Occurrence? {
        val now = ZonedDateTime.now()
        return occurrences(c, changes, LocalDate.now(), LocalDate.now().plusDays(35))
            .firstOrNull { it.counts && it.start().minusMinutes(leadMinutes.toLong()).isAfter(now) }
    }

    /** Lezioni fatte fino a oggi (le assenze e le annullate non contano, i recuperi sì). */
    fun done(c: Course, changes: List<LessonChange>, fallbackStart: LocalDate?): Int {
        val from = c.start() ?: fallbackStart ?: return 0
        val today = LocalDate.now()
        return occurrences(c, changes, from, today).count { it.counts }
    }

    /** Assenze da recuperare ancora aperte. */
    fun toRecover(c: Course, changes: List<LessonChange>): Int {
        val mine = changes.filter { it.courseId == c.id }
        return (mine.count { it.kind == "ABSENT" && it.recover } - mine.count { it.kind == "EXTRA" && it.recover }).coerceAtLeast(0)
    }
}
