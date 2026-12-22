package com.giordanocaroscio.jordantennis.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.giordanocaroscio.jordantennis.MainActivity
import com.giordanocaroscio.jordantennis.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Impostazioni delle notifiche, salvate sul telefono. */
class NotificationSettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var remindersOn: Boolean
        get() = prefs.getBoolean("reminders_on", false)
        set(v) = prefs.edit().putBoolean("reminders_on", v).apply()

    /** Minuti di anticipo del promemoria. */
    var leadMinutes: Int
        get() = prefs.getInt("lead_min", 60)
        set(v) = prefs.edit().putInt("lead_min", v).apply()

    var favorites: List<String>
        get() = (prefs.getStringSet("favorites", emptySet()) ?: emptySet()).sortedBy { it.lowercase() }
        set(v) = prefs.edit().putStringSet("favorites", v.toSet()).apply()

    companion object {
        val LEADS = listOf(15 to "15 min", 30 to "30 min", 60 to "1 ora", 120 to "2 ore", 1440 to "1 giorno")
    }
}

/** Programma e annulla i promemoria delle partite in agenda. */
object Reminders {
    const val CHANNEL = "partite"
    private const val EXTRA_ID = "game_id"
    private const val EXTRA_TITLE = "title"
    private const val EXTRA_TEXT = "text"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL, "Promemoria partite", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "Avvisi prima delle tue partite in agenda"
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Ora reale (nel fuso del telefono) di una data di calendario salvata in agenda. */
    private fun realMillis(calendarMillis: Long): Long =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(calendarMillis), ZoneOffset.UTC)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun pending(context: Context, gameId: Long, extras: Intent.() -> Unit = {}): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_ID, gameId).apply(extras)
        return PendingIntent.getBroadcast(
            context, gameId.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun schedule(context: Context, game: Game, place: Place?) {
        cancel(context, game.id)
        val settings = NotificationSettings(context)
        if (!settings.remindersOn || game.outcome != -1 || game.id <= 0) return
        val lead = settings.leadMinutes
        val start = realMillis(game.dateTime)
        val trigger = start - lead * 60_000L
        if (start <= System.currentTimeMillis()) return
        val whenText = NotificationSettings.LEADS.firstOrNull { it.first == lead }?.second ?: "$lead min"
        val time = LocalDateTime.ofInstant(Instant.ofEpochMilli(game.dateTime), ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern("EEE d MMM 'alle' HH:mm", Locale.ITALIAN))
        val where = listOfNotNull(place?.name, game.court.takeIf { it.isNotBlank() }?.let { "campo $it" }).joinToString(", ")
        val title = "${game.type} tra $whenText"
        val text = listOf(time, where, game.players).filter { it.isNotBlank() }.joinToString(" · ")
        val pi = pending(context, game.id) { putExtra(EXTRA_TITLE, title); putExtra(EXTRA_TEXT, text) }
        val am = context.getSystemService(AlarmManager::class.java)
        // Allarme non esatto: non servono permessi speciali, può arrivare con qualche minuto di ritardo
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, maxOf(trigger, System.currentTimeMillis() + 5_000), pi)
    }

    private const val COURSE_BASE = 1_000_000
    private const val EXTRA_COURSE = "course_id"

    /** Prossima lezione (ora reale) a cui si può ancora mandare il promemoria. */
    fun nextLesson(c: Course, leadMinutes: Int, from: java.time.ZonedDateTime = java.time.ZonedDateTime.now()): java.time.ZonedDateTime? {
        val days = c.dayList()
        if (days.isEmpty()) return null
        // Se il periodo non è ancora iniziato si parte dalla sua data di inizio
        val base = listOfNotNull(from.toLocalDate(), c.start()).max()
        return (0..14).asSequence()
            .map { base.plusDays(it.toLong()) }
            .filter { it.dayOfWeek.value in days && c.isActive(it) }
            .map { it.atTime(c.hour, c.minute).atZone(ZoneId.systemDefault()) }
            .firstOrNull { it.minusMinutes(leadMinutes.toLong()).isAfter(from) }
    }

    fun scheduleCourse(context: Context, c: Course, place: Place?, changes: List<LessonChange>) {
        cancelCourse(context, c.id)
        val settings = NotificationSettings(context)
        if (!settings.remindersOn || c.id <= 0) return
        val lead = settings.leadMinutes
        // Tiene conto di spostamenti, assenze, annullamenti e recuperi
        val occ = Lessons.nextForReminder(c, changes, lead) ?: return
        val start = occ.start()
        val whenText = NotificationSettings.LEADS.firstOrNull { it.first == lead }?.second ?: "$lead min"
        val end = start.plusMinutes(c.durationMin.toLong())
        val fmt = DateTimeFormatter.ofPattern("HH:mm")
        val text = listOf(
            "${start.format(DateTimeFormatter.ofPattern("EEEE d MMM", Locale.ITALIAN))}, ${start.format(fmt)}-${end.format(fmt)}",
            place?.name.orEmpty(), c.instructor.takeIf { it.isNotBlank() }?.let { "con $it" }.orEmpty(),
        ).filter { it.isNotBlank() }.joinToString(" · ")
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(EXTRA_COURSE, c.id)
            .putExtra(EXTRA_ID, COURSE_BASE + c.id)
            .putExtra(EXTRA_TITLE, "${c.name} tra $whenText")
            .putExtra(EXTRA_TEXT, text)
        val pi = PendingIntent.getBroadcast(
            context, (COURSE_BASE + c.id).toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val trigger = start.minusMinutes(lead.toLong()).toInstant().toEpochMilli()
        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
    }

    fun cancelCourse(context: Context, courseId: Long) {
        val pi = PendingIntent.getBroadcast(
            context, (COURSE_BASE + courseId).toInt(), Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        context.getSystemService(AlarmManager::class.java).cancel(pi)
    }

    /** Dopo un promemoria del corso, programma subito quello della lezione successiva. */
    internal suspend fun afterCourseReminder(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_COURSE, 0)
        if (id <= 0) return
        val db = AgendaDb.get(context)
        val c = db.courses().byId(id) ?: return
        scheduleCourse(context, c, c.placeId?.let { db.places().byId(it) }, db.lessonChanges().forCourse(id))
    }

    fun cancel(context: Context, gameId: Long) {
        context.getSystemService(AlarmManager::class.java).cancel(pending(context, gameId))
    }

    /** Riprogramma tutto: dopo un cambio di impostazioni o un riavvio del telefono. */
    suspend fun rescheduleAll(context: Context) {
        val db = AgendaDb.get(context)
        val places = db.places().all().first().associateBy { it.id }
        db.games().all().first().forEach { schedule(context, it, places[it.placeId]) }
        val changes = db.lessonChanges().all().first()
        db.courses().all().first().forEach { scheduleCourse(context, it, places[it.placeId], changes) }
    }

    internal fun show(context: Context, intent: Intent) {
        if (!canNotify(context)) return
        createChannel(context)
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setColor(0xFFC4501F.toInt())
            .setContentTitle(intent.getStringExtra(EXTRA_TITLE) ?: "Partita di tennis")
            .setContentText(intent.getStringExtra(EXTRA_TEXT) ?: "")
            .setStyle(NotificationCompat.BigTextStyle().bigText(intent.getStringExtra(EXTRA_TEXT) ?: ""))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(intent.getLongExtra(EXTRA_ID, 0).toInt(), n)
        } catch (_: SecurityException) { }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.show(context, intent)
        // Corsi: la settimana dopo c'è un'altra lezione
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { Reminders.afterCourseReminder(context, intent) } finally { result.finish() }
        }
    }
}

/** Dopo il riavvio Android cancella gli allarmi: li rimettiamo. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { Reminders.rescheduleAll(context) } finally { result.finish() }
        }
    }
}
