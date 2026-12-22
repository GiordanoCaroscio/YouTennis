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
    val startDay: Long? = null,   // inizio del periodo (giorni dal 1970); null = non indicato
    val endDay: Long? = null,     // fine del periodo; null = ancora in corso
) {
    fun start(): java.time.LocalDate? = startDay?.let { java.time.LocalDate.ofEpochDay(it) }
    fun end(): java.time.LocalDate? = endDay?.let { java.time.LocalDate.ofEpochDay(it) }
    fun isActive(on: java.time.LocalDate = java.time.LocalDate.now()): Boolean =
        (start()?.let { !on.isBefore(it) } ?: true) && (end()?.let { !on.isAfter(it) } ?: true)

    fun dayList(): List<Int> = days.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.sorted()
}

/**
 * Eccezione a una singola lezione del corso.
 * kind: MOVED (spostata), ABSENT (assente), CANCELLED (annullata), EXTRA (recupero o lezione in più).
 * originalDay: la lezione prevista che cambia (null per EXTRA). newDay/newHour/newMinute: nuova data (MOVED, EXTRA).
 * recover: per ABSENT = da recuperare; per EXTRA = è il recupero di un'assenza.
 */
@Entity(tableName = "lesson_changes")
data class LessonChange(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: Long,
    val originalDay: Long? = null,
    val kind: String,
    val newDay: Long? = null,
    val newHour: Int? = null,
    val newMinute: Int? = null,
    val recover: Boolean = false,
    val note: String = "",
)

@Dao
interface LessonChangeDao {
    @Query("SELECT * FROM lesson_changes")
    fun all(): Flow<List<LessonChange>>

    @Query("SELECT * FROM lesson_changes WHERE courseId = :courseId")
    suspend fun forCourse(courseId: Long): List<LessonChange>

    @Upsert suspend fun save(c: LessonChange): Long
    @Delete suspend fun delete(c: LessonChange)

    @Query("DELETE FROM lesson_changes WHERE courseId = :courseId")
    suspend fun deleteForCourse(courseId: Long)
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

/** Dalla versione 2 alla 3: date di inizio e fine dei periodi del corso. */
private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `courses` ADD COLUMN `startDay` INTEGER")
        db.execSQL("ALTER TABLE `courses` ADD COLUMN `endDay` INTEGER")
    }
}

/** Dalla versione 3 alla 4: eccezioni alle singole lezioni (spostamenti, assenze, recuperi). */
private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `lesson_changes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`courseId` INTEGER NOT NULL, `originalDay` INTEGER, `kind` TEXT NOT NULL, `newDay` INTEGER, " +
                "`newHour` INTEGER, `newMinute` INTEGER, `recover` INTEGER NOT NULL, `note` TEXT NOT NULL)"
        )
    }
}

@Database(
    entities = [Player::class, Place::class, Game::class, Course::class, LessonChange::class],
    version = 4, exportSchema = false,
)
abstract class AgendaDb : RoomDatabase() {
    abstract fun players(): PlayerDao
    abstract fun places(): PlaceDao
    abstract fun games(): GameDao
    abstract fun courses(): CourseDao
    abstract fun lessonChanges(): LessonChangeDao

    companion object {
        @Volatile private var instance: AgendaDb? = null
        fun get(context: Context): AgendaDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AgendaDb::class.java, "agenda.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build().also { instance = it }
        }
    }
}
