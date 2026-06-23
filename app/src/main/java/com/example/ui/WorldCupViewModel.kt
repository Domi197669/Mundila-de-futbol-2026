package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiService
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WorldCupViewModel(application: Application) : AndroidViewModel(application) {

    private val database = WorldCupDatabase.getDatabase(application)
    private val repository = WorldCupRepository(database)

    // UI Navigation Tab
    private val _currentTab = MutableStateFlow(0) // 0: Matches/Live, 1: Positions, 2: Stadia, 3: Players, 4: News
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    // Match alerts set by users
    private val _userMatchAlerts = MutableStateFlow<Set<String>>(emptySet())
    val userMatchAlerts: StateFlow<Set<String>> = _userMatchAlerts.asStateFlow()

    // GEMINI generation states
    private val _isGeneratingNews = MutableStateFlow(false)
    val isGeneratingNews: StateFlow<Boolean> = _isGeneratingNews.asStateFlow()

    private val _generationError = MutableStateFlow<String?>(null)
    val generationError: StateFlow<String?> = _generationError.asStateFlow()

    // Expose flows from room database
    val matches: StateFlow<List<MatchEntity>> = repository.allMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerStats: StateFlow<List<PlayerStatsEntity>> = repository.allPlayerStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val news: StateFlow<List<NewsEntity>> = repository.allNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stadiums: StateFlow<List<StadiumEntity>> = repository.allStadiums
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val standings: StateFlow<List<GroupStandingEntity>> = repository.allStandings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initializeDatabaseIfNeeded()
            // Start the live simulation loop
            startLiveSimulation()
        }
    }

    fun setTab(index: Int) {
        _currentTab.value = index
    }

    // Toggle match notification alerts
    fun toggleMatchAlert(matchId: String) {
        viewModelScope.launch {
            val updatedAlerts = _userMatchAlerts.value.toMutableSet()
            val finalVal = if (updatedAlerts.contains(matchId)) {
                updatedAlerts.remove(matchId)
                false
            } else {
                updatedAlerts.add(matchId)
                true
            }
            _userMatchAlerts.value = updatedAlerts
            repository.setAlertEnabled(matchId, finalVal)
            
            // Insert notification confirming registration
            val match = matches.value.firstOrNull { it.id == matchId }
            if (match != null && finalVal) {
                repository.insertNotification(
                    NotificationEntity(
                        type = "ALERT",
                        title = "Alerta Programada 🔔",
                        message = "Recibirás una notificación inmediata sobre el inicio y goles de ${match.teamA} vs ${match.teamB}.",
                        matchId = matchId
                    )
                )
            }
        }
    }

    // --- LIVE TOURNAMENT SIMULATION ENGINE ---
    // Simulates a live match in progress (Brasil vs España, match5)
    private var simulationJobRunning = false

    private fun startLiveSimulation() {
        if (simulationJobRunning) return
        simulationJobRunning = true
        viewModelScope.launch {
            while (true) {
                delay(12000) // Simulates 1 minute every 12 seconds
                advanceSimulationMinute()
            }
        }
    }

    suspend fun advanceSimulationMinute() = withContext(Dispatchers.IO) {
        val liveMatch = matches.value.firstOrNull { it.id == "match5" } ?: return@withContext
        if (liveMatch.status != "LIVE") return@withContext

        val nextMin = liveMatch.minute + 1
        if (nextMin > 90) {
            // Finish Match
            val finishedMatch = liveMatch.copy(
                status = "FINISHED",
                minute = 90,
                eventsText = liveMatch.eventsText + ";90|VAR_CHECK|Fin del Partido|VAR|El árbitro decreta el final del emocionante partido en Atlanta."
            )
            repository.updateMatch(finishedMatch)
            
            repository.insertNotification(
                NotificationEntity(
                    type = "ALERT",
                    title = "¡Final del Partido! 🏁",
                    message = "Brasil y España concluyen su encuentro. Marcador de ${finishedMatch.scoreA}-${finishedMatch.scoreB}.",
                    matchId = liveMatch.id
                )
            )
            return@withContext
        }

        var updatedMatch = liveMatch.copy(minute = nextMin)

        when (nextMin) {
            80 -> {
                // Trigger VAR review
                updatedMatch = updatedMatch.copy(
                    status = "VAR_CHECK",
                    eventsText = liveMatch.eventsText + ";80|VAR_CHECK|Incidente del VAR|VAR|Revisando posible fuera de juego en jugada de gol de España..."
                )
                repository.insertNotification(
                    NotificationEntity(
                        type = "VAR",
                        title = "🔍 REVISIÓN DEL VAR (Min 80)",
                        message = "Se revisa fuera de juego de Álvaro Morata tras empujar el balón a las redes de Brasil.",
                        matchId = liveMatch.id
                    )
                )
            }
            82 -> {
                // Annulling goal by VAR
                updatedMatch = updatedMatch.copy(
                    status = "LIVE",
                    eventsText = updatedMatch.eventsText + ";82|VAR_CHECK|Gol Anulado por VAR|VAR|El VAR confirma fuera de juego. GOL ANULADO. Marcador sigue 1-1."
                )
                repository.insertNotification(
                    NotificationEntity(
                        type = "VAR",
                        title = "❌ GOL ANULADO POR EL VAR",
                        message = "Se decretó fuera de juego de España. El partido sigue empatado 1-1.",
                        matchId = liveMatch.id
                    )
                )
            }
            86 -> {
                // Goal Brasil
                updatedMatch = updatedMatch.copy(
                    scoreA = 2,
                    eventsText = updatedMatch.eventsText + ";86|GOAL|Vinícius Júnior|Brasil|¡¡GOOOL!! Vinícius Júnior se escapa mano a mano y la pica sutilmente ante la salida del arquero."
                )
                repository.insertNotification(
                    NotificationEntity(
                        type = "GOAL",
                        title = "¡¡¡GOOOOL DE BRASIL!!! ⚽🇧🇷",
                        message = "¡Marcó Vinícius Júnior! Doblete de la estrella brasileña. Brasil 2 - 1 España.",
                        matchId = liveMatch.id
                    )
                )
                // Real-time table update: Update Brasil standings
                updateGroupStandingLiveData("Brasil", wonAdd = 1, drawnAdd = -1, lostAdd = 0, gfAdd = 1, ptsAdd = 2)
                updateGroupStandingLiveData("España", wonAdd = 0, drawnAdd = -1, lostAdd = 1, gfAdd = 0, ptsAdd = -1)

                // Real-time player statistics update: Increments Vinícius' goal count in local DB
                updatePlayerGoalData("Vinícius Júnior", 1)
            }
        }

        repository.updateMatch(updatedMatch)
    }

    // Restart live match to run again for users
    fun resetLiveMatchSimulation() {
        viewModelScope.launch {
            val liveMatch = matches.value.firstOrNull { it.id == "match5" } ?: return@launch
            // Reset to minute 75
            val resetMatch = liveMatch.copy(
                status = "LIVE",
                scoreA = 1,
                scoreB = 1,
                minute = 75,
                eventsText = "15|GOAL|Lamine Yamal|España|Recorte espectacular hacia el centro y remate al segundo palo con la zurda;38|GOAL|Vinícius Júnior|Brasil|Carrera supersónica por la izquierda y definición exquisita por abajo del arquero"
            )
            repository.updateMatch(resetMatch)

            // Reset standings (standings were initially draw)
            resetGroupStandingLiveData("Brasil")
            resetGroupStandingLiveData("España")

            // Reset player stats
            resetPlayerGoalData("Vinícius Júnior")

            repository.insertNotification(
                NotificationEntity(
                    type = "ALERT",
                    title = "Simulación Reiniciada 🛠️",
                    message = "El partido en vivo Brasil vs España se ha reestablecido al Minuto 75. ¡Observa los eventos en vivo!",
                    matchId = liveMatch.id
                )
            )
        }
    }

    private suspend fun updateGroupStandingLiveData(team: String, wonAdd: Int, drawnAdd: Int, lostAdd: Int, gfAdd: Int, ptsAdd: Int) {
        val standing = standings.value.firstOrNull { it.teamName == team } ?: return
        val updated = standing.copy(
            won = (standing.won + wonAdd).coerceAtLeast(0),
            drawn = (standing.drawn + drawnAdd).coerceAtLeast(0),
            lost = (standing.lost + lostAdd).coerceAtLeast(0),
            goalsFor = (standing.goalsFor + gfAdd).coerceAtLeast(0),
            points = (standing.points + ptsAdd).coerceAtLeast(0),
            goalDifference = (standing.goalsFor + gfAdd) - standing.goalsAgainst
        )
        repository.updateStanding(updated)
    }

    private suspend fun resetGroupStandingLiveData(team: String) {
        val standing = standings.value.firstOrNull { it.teamName == team } ?: return
        val updated = standing.copy(
            played = 1,
            won = 0,
            drawn = 1,
            lost = 0,
            goalsFor = 1,
            goalsAgainst = 1,
            points = 1,
            goalDifference = 0
        )
        repository.updateStanding(updated)
    }

    private suspend fun updatePlayerGoalData(name: String, goalsAdd: Int) {
        val player = playerStats.value.firstOrNull { it.name == name } ?: return
        val updated = player.copy(
            goals = player.goals + goalsAdd,
            rating = 8.9
        )
        repository.updatePlayer(updated)
    }

    private suspend fun resetPlayerGoalData(name: String) {
        val player = playerStats.value.firstOrNull { it.name == name } ?: return
        val updated = player.copy(
            goals = 1,
            rating = 8.0
        )
        repository.updatePlayer(updated)
    }

    // --- GEMINI AI NEWS GENERATION TRIGGER ---
    fun generateAiNewsForTopic(topic: String) {
        viewModelScope.launch {
            _isGeneratingNews.value = true
            _generationError.value = null
            try {
                val fullText = GeminiService.generateNews(topic)
                
                // Parse Title
                var title = "Análisis AI del Mundial"
                var content = fullText
                if (fullText.startsWith("TÍTULO:")) {
                    val lines = fullText.split("\n")
                    title = lines.first().replace("TÍTULO:", "").trim()
                    content = lines.drop(1).joinToString("\n").trim()
                }

                val newsEntity = NewsEntity(
                    title = title,
                    excerpt = if (content.length > 110) content.substring(0, 110) + "..." else content,
                    content = content,
                    isAiGenerated = true
                )
                repository.insertNews(newsEntity)

                repository.insertNotification(
                    NotificationEntity(
                        type = "ALERT",
                        title = "📰 Nueva Noticia de la IA",
                        message = "La Redacción de Inteligencia Artificial ha publicado: '$title'."
                    )
                )
            } catch (e: Exception) {
                _generationError.value = e.localizedMessage
            } finally {
                _isGeneratingNews.value = false
            }
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }

    fun clearAiNews() {
        viewModelScope.launch {
            repository.clearAiNews()
        }
    }
}
