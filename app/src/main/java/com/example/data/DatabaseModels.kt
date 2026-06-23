package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val teamA: String,
    val teamB: String,
    val scoreA: Int,
    val scoreB: Int,
    val status: String, // "UPCOMING", "LIVE", "VAR_CHECK", "FINISHED"
    val startTime: String, // e.g., "16:00"
    val matchDate: String, // e.g., "15 Jun"
    val groupName: String, // e.g., "Grupo A"
    val stage: String, // "Fase de Grupos", "Dieciseisavos", "Octavos", "Cuartos", "Semifinales", "Final"
    val stadiumName: String,
    val eventsText: String, // Format: "time|type|player|team|detail;time|..."
    val isAlertEnabled: Boolean = false,
    val isLiveSimulated: Boolean = false, // If we are simulating real-time updates
    val minute: Int = 0 // For live games
)

@Entity(tableName = "player_stats")
data class PlayerStatsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val team: String,
    val position: String,
    val goals: Int,
    val assists: Int,
    val matchesPlayed: Int,
    val rating: Double,
    val yellowCards: Int = 0,
    val redCards: Int = 0
)

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val excerpt: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAiGenerated: Boolean = false
)

@Entity(tableName = "stadiums")
data class StadiumEntity(
    @PrimaryKey val id: String,
    val name: String,
    val city: String,
    val country: String,
    val capacity: String,
    val description: String,
    val keyMatches: String // Semi-colon separated matches
)

@Entity(tableName = "group_standings")
data class GroupStandingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupName: String,
    val teamName: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val points: Int,
    val goalDifference: Int
)

@Entity(tableName = "live_notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "GOAL", "VAR", "ALERT", "MATCH_START"
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val matchId: String? = null
)

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY matchDate ASC, startTime ASC")
    fun getAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :id")
    suspend fun getMatchById(id: String): MatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Query("UPDATE matches SET isAlertEnabled = :enabled WHERE id = :id")
    suspend fun setAlertEnabled(id: String, enabled: Boolean)
}

@Dao
interface PlayerStatsDao {
    @Query("SELECT * FROM player_stats ORDER BY goals DESC, assists DESC")
    fun getAllPlayerStats(): Flow<List<PlayerStatsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: List<PlayerStatsEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateStats(player: PlayerStatsEntity)
}

@Dao
interface NewsDao {
    @Query("SELECT * FROM news ORDER BY timestamp DESC")
    fun getAllNews(): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNews(newsList: List<NewsEntity>)

    @Query("DELETE FROM news WHERE isAiGenerated = 1")
    suspend fun clearAiNews()
}

@Dao
interface StadiumDao {
    @Query("SELECT * FROM stadiums")
    fun getAllStadiums(): Flow<List<StadiumEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStadiums(stadiums: List<StadiumEntity>)
}

@Dao
interface GroupStandingDao {
    @Query("SELECT * FROM group_standings ORDER BY groupName ASC, points DESC, goalDifference DESC, goalsFor DESC")
    fun getAllStandings(): Flow<List<GroupStandingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStandings(standings: List<GroupStandingEntity>)

    @Update
    suspend fun updateStanding(standing: GroupStandingEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM live_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("DELETE FROM live_notifications")
    suspend fun clearNotifications()
}

@Database(
    entities = [
        MatchEntity::class,
        PlayerStatsEntity::class,
        NewsEntity::class,
        StadiumEntity::class,
        GroupStandingEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WorldCupDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun playerDao(): PlayerStatsDao
    abstract fun newsDao(): NewsDao
    abstract fun stadiumDao(): StadiumDao
    abstract fun standingsDao(): GroupStandingDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: WorldCupDatabase? = null

        fun getDatabase(context: Context): WorldCupDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WorldCupDatabase::class.java,
                    "worldcup_2026_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
