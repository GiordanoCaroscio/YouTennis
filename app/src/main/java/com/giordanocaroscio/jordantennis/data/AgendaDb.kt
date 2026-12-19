package com.giordanocaroscio.jordantennis.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/** Un giocatore del nostro gruppo. */
@Entity(tableName = "players")
data class Player(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val level: String = "",
    val notes: String = "",
)

/** Un circolo o un campo dove giochiamo. */
@Entity(tableName = "places")
data class Place(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String = "",
    val surface: String = "Terra rossa",
    val notes: String = "",
)

/**
 * Una partita in agenda.
 * dateTime: data e ora "di calendario" salvate come millisecondi UTC
 * (così il giorno scelto non cambia mai con il fuso orario).
 * outcome: -1 da giocare / non segnato, 0 persa, 1 vinta.
 */
@Entity(tableName = "games")
data class Game(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateTime: Long,
    val placeId: Long? = null,
    val court: String = "",
    val type: String = "Singolare",
    val players: String = "",
    val result: String = "",
    val outcome: Int = -1,
    val notes: String = "",
)

/**
 * Corso o allenamento che si ripete ogni settimana.
 * days: giorni della settimana separati da virgola, 1 = lunedì ... 7 = domenica.
 */
@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val placeId: Long? = null,
    val instructor: String = "",
    val days: String = "",
    val hour: Int = 19,
    val minute: Int = 0,
    val durationMin: Int = 60,
    val notes: String = "",
) {
    fun dayList(): List<Int> = days.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.sorted()
}

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY name COLLATE NOCASE")
    fun all(): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE id = :id")
    suspend fun byId(id: Long): Player?

    @Upsert suspend fun save(p: Player)
    @Delete suspend fun delete(p: Player)
}

@Dao
interface PlaceDao {
    @Query("SELECT * FROM places ORDER BY name COLLATE NOCASE")
    fun all(): Flow<List<Place>>

    @Query("SELECT * FROM places WHERE id = :id")
    suspend fun byId(id: Long): Place?

    @Upsert suspend fun save(p: Place)
    @Delete suspend fun delete(p: Place)
}

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY dateTime DESC")
    fun all(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun byId(id: Long): Game?

    @Upsert suspend fun save(g: Game): Long
    @Delete suspend fun delete(g: Game)
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY name COLLATE NOCASE")
    fun all(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun byId(id: Long): Course?

    @Upsert suspend fun save(c: Course): Long
    @Delete suspend fun delete(c: Course)
}

/** Dalla versione 1 alla 2: aggiunta la tabella dei corsi, senza perdere i dati. */
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `courses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, " +
                "`placeId` INTEGER, `instructor` TEXT NOT NULL, `days` TEXT NOT NULL, `hour` INTEGER NOT NULL, " +
                "`minute` INTEGER NOT NULL, `durationMin` INTEGER NOT NULL, `notes` TEXT NOT NULL)"
        )
    }
}

@Database(entities = [Player::class, Place::class, Game::class, Course::class], version = 2, exportSchema = false)
abstract class AgendaDb : RoomDatabase() {
    abstract fun players(): PlayerDao
    abstract fun places(): PlaceDao
    abstract fun games(): GameDao
    abstract fun courses(): CourseDao

    companion object {
        @Volatile private var instance: AgendaDb? = null
        fun get(context: Context): AgendaDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AgendaDb::class.java, "agenda.db")
                .addMigrations(MIGRATION_1_2)
                .build().also { instance = it }
        }
    }
}
