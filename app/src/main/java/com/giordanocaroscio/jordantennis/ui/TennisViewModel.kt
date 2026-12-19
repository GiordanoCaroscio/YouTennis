package com.giordanocaroscio.jordantennis.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.giordanocaroscio.jordantennis.data.AgendaDb
import com.giordanocaroscio.jordantennis.data.Course
import com.giordanocaroscio.jordantennis.data.Game
import com.giordanocaroscio.jordantennis.data.Place
import com.giordanocaroscio.jordantennis.data.NotificationSettings
import com.giordanocaroscio.jordantennis.data.Player
import com.giordanocaroscio.jordantennis.data.Reminders
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TennisViewModel(private val app: Application) : ViewModel() {
    private val db = AgendaDb.get(app)
    private val prefs = app.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)

    /** Ogni tocco della pallina gialla incrementa questo valore: le pagine ufficiali si ricaricano. */
    var refreshTick by mutableIntStateOf(0)
        private set
    fun refresh() { refreshTick++ }

    /** Link d'invito del gruppo WhatsApp del tennis (chat.whatsapp.com/...). */
    var whatsappGroup by mutableStateOf(prefs.getString("wa_group", "") ?: "")
        private set
    fun saveWhatsappGroup(link: String) {
        whatsappGroup = link.trim()
        prefs.edit().putString("wa_group", whatsappGroup).apply()
    }

    // ---------- Agenda ----------
    val players: StateFlow<List<Player>> = db.players().all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val places: StateFlow<List<Place>> = db.places().all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val games: StateFlow<List<Game>> = db.games().all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val courses: StateFlow<List<Course>> = db.courses().all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    suspend fun course(id: Long) = db.courses().byId(id)
    fun save(c: Course) = viewModelScope.launch {
        val rowId = db.courses().save(c)
        val id = if (c.id > 0) c.id else rowId
        Reminders.scheduleCourse(app, c.copy(id = id), c.placeId?.let { db.places().byId(it) })
    }
    fun delete(c: Course) = viewModelScope.launch { db.courses().delete(c); Reminders.cancelCourse(app, c.id) }

    suspend fun player(id: Long) = db.players().byId(id)
    suspend fun place(id: Long) = db.places().byId(id)
    suspend fun game(id: Long) = db.games().byId(id)

    fun save(p: Player) = viewModelScope.launch { db.players().save(p) }
    fun save(p: Place) = viewModelScope.launch { db.places().save(p) }
    fun save(g: Game) = viewModelScope.launch {
        val rowId = db.games().save(g)
        val id = if (g.id > 0) g.id else rowId
        Reminders.schedule(app, g.copy(id = id), g.placeId?.let { db.places().byId(it) })
    }
    fun delete(p: Player) = viewModelScope.launch { db.players().delete(p) }
    fun delete(p: Place) = viewModelScope.launch { db.places().delete(p) }
    fun delete(g: Game) = viewModelScope.launch { db.games().delete(g); Reminders.cancel(app, g.id) }

    // ---------- Notifiche e preferiti ----------
    val notif = NotificationSettings(app)
    var remindersOn by mutableStateOf(notif.remindersOn)
        private set
    var leadMinutes by mutableIntStateOf(notif.leadMinutes)
        private set
    var favorites by mutableStateOf(notif.favorites)
        private set

    fun setReminders(on: Boolean) { notif.remindersOn = on; remindersOn = on; reschedule() }
    fun setLead(min: Int) { notif.leadMinutes = min; leadMinutes = min; reschedule() }
    fun addFavorite(name: String) {
        val n = name.trim()
        if (n.isNotEmpty() && favorites.none { it.equals(n, true) }) { notif.favorites = favorites + n; favorites = notif.favorites }
    }
    fun removeFavorite(name: String) { notif.favorites = favorites - name; favorites = notif.favorites }
    private fun reschedule() = viewModelScope.launch { Reminders.rescheduleAll(app) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TennisViewModel(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!)
            }
        }
    }
}
