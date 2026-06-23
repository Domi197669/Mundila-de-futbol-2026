package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WorldCupRepository(private val database: WorldCupDatabase) {

    val allMatches: Flow<List<MatchEntity>> = database.matchDao().getAllMatches()
    val allPlayerStats: Flow<List<PlayerStatsEntity>> = database.playerDao().getAllPlayerStats()
    val allNews: Flow<List<NewsEntity>> = database.newsDao().getAllNews()
    val allStadiums: Flow<List<StadiumEntity>> = database.stadiumDao().getAllStadiums()
    val allStandings: Flow<List<GroupStandingEntity>> = database.standingsDao().getAllStandings()
    val allNotifications: Flow<List<NotificationEntity>> = database.notificationDao().getAllNotifications()

    // Self-healing database initializer
    suspend fun initializeDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        val matchesDao = database.matchDao()
        val currentMatches = matchesDao.getAllMatches().firstOrNull()
        if (currentMatches.isNullOrEmpty()) {
            // First run, populate all datasets
            matchesDao.insertMatches(PrepopulationData.getInitialMatches())
            database.stadiumDao().insertStadiums(PrepopulationData.getStadiums())
            database.playerDao().insertStats(PrepopulationData.getInitialPlayerStats())
            database.newsDao().insertAllNews(PrepopulationData.getInitialNews())
            database.standingsDao().insertStandings(PrepopulationData.getInitialStandings())
            
            // Log initial notifications
            val notificationDao = database.notificationDao()
            notificationDao.insertNotification(
                NotificationEntity(
                    type = "ALERT",
                    title = "¡Bienvenidos al Mundial 2026!",
                    message = "La Copa del Mundo en Norteamérica ha comenzado. Sigue el fixture, alertas y VAR en vivo aquí.",
                    timestamp = System.currentTimeMillis() - 7200000
                )
            )
            notificationDao.insertNotification(
                NotificationEntity(
                    type = "GOAL",
                    title = "¡Fin del partido en el Azteca!",
                    message = "México se impone 2-1 ante Eslovaquia con goles de Hirving Lozano y Santi Giménez.",
                    timestamp = System.currentTimeMillis() - 3600000,
                    matchId = "match1"
                )
            )
        }
    }

    suspend fun updateMatch(match: MatchEntity) = withContext(Dispatchers.IO) {
        database.matchDao().updateMatch(match)
    }

    suspend fun setAlertEnabled(id: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        database.matchDao().setAlertEnabled(id, enabled)
    }

    suspend fun insertNews(news: NewsEntity) = withContext(Dispatchers.IO) {
        database.newsDao().insertNews(news)
    }

    suspend fun clearAiNews() = withContext(Dispatchers.IO) {
        database.newsDao().clearAiNews()
    }

    suspend fun insertNotification(notification: NotificationEntity) = withContext(Dispatchers.IO) {
        database.notificationDao().insertNotification(notification)
    }

    suspend fun updatePlayer(player: PlayerStatsEntity) = withContext(Dispatchers.IO) {
        database.playerDao().updateStats(player)
    }

    suspend fun clearNotifications() = withContext(Dispatchers.IO) {
        database.notificationDao().clearNotifications()
    }

    suspend fun updateStanding(standing: GroupStandingEntity) = withContext(Dispatchers.IO) {
        database.standingsDao().updateStanding(standing)
    }
}
