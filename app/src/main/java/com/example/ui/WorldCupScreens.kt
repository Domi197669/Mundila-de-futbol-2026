package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainWorldCupDashboard(
    viewModel: WorldCupViewModel,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val matches by viewModel.matches.collectAsState()
    val standings by viewModel.standings.collectAsState()
    val playerStats by viewModel.playerStats.collectAsState()
    val newsList by viewModel.news.collectAsState()
    val stadiumsList by viewModel.stadiums.collectAsState()
    val notificationsList by viewModel.notifications.collectAsState()

    val isGenerating by viewModel.isGeneratingNews.collectAsState()
    val generationError by viewModel.generationError.collectAsState()

    var showNotificationsDialog by remember { mutableStateOf(false) }
    var selectedMatchForDetails by remember { mutableStateOf<MatchEntity?>(null) }
    var showAiGeneratorDialog by remember { mutableStateOf(false) }

    // Floating real-time toast banner for goals/VAR
    val latestNotification = notificationsList.firstOrNull { 
        it.timestamp > System.currentTimeMillis() - 7000 // Show if triggered in last 7 seconds
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Small styled ball + 26 badge matching application logo
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(MundialCyan, MundialPink)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "26",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Column {
                            Text(
                                text = "MUNDIAL 2026",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "🚨 EN VIVO & VAR AL MINUTO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MundialGreen,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(
                            onClick = { showNotificationsDialog = true },
                            modifier = Modifier.testTag("notifications_icon")
                        ) {
                            Icon(
                                imageVector = if (notificationsList.isNotEmpty()) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                contentDescription = "Alertas y Notificaciones",
                                tint = if (notificationsList.isNotEmpty()) MundialCyan else Color.White
                            )
                        }
                        if (notificationsList.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MundialPink)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    Triple("Partidos", Icons.Default.SportsSoccer, "matches_tab"),
                    Triple("Grupos", Icons.Default.Leaderboard, "groups_tab"),
                    Triple("Goleadores", Icons.Default.Star, "players_tab"),
                    Triple("Estadios", Icons.Default.LocationOn, "stadiums_tab"),
                    Triple("Noticias", Icons.Default.Newspaper, "news_tab")
                )

                tabs.forEachIndexed { index, pair ->
                    NavigationBarItem(
                        selected = currentTab == index,
                        onClick = { viewModel.setTab(index) },
                        icon = { 
                            Icon(
                                imageVector = pair.second, 
                                contentDescription = pair.first,
                                tint = if (currentTab == index) MundialCyan else TextSecondary
                            ) 
                        },
                        label = { 
                            Text(
                                text = pair.first, 
                                fontWeight = if (currentTab == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MundialCyan,
                            selectedTextColor = MundialCyan,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = BorderColor
                        ),
                        modifier = Modifier.testTag(pair.third)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(innerPadding)
        ) {
            // Main views switcher
            Crossfade(
                targetState = currentTab, 
                label = "MainCrossfade",
                modifier = Modifier.fillMaxSize()
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> MatchesScreen(
                        matches = matches,
                        viewModel = viewModel,
                        onMatchClick = { selectedMatchForDetails = it }
                    )
                    1 -> StandingsScreen(standings = standings)
                    2 -> PlayerScoresScreen(playerStats = playerStats)
                    3 -> StadiumsScreen(stadiums = stadiumsList)
                    4 -> NewsScreen(
                        newsList = newsList,
                        isGenerating = isGenerating,
                        generationError = generationError,
                        onAiClick = { showAiGeneratorDialog = true },
                        onClearClick = { viewModel.clearAiNews() }
                    )
                }
            }

            // Real-time Push Alert Banner Overlay inside the App Screen (Auto-dismiss floating card)
            AnimatedVisibility(
                visible = latestNotification != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .widthIn(max = 480.dp)
            ) {
                latestNotification?.let { notif ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = when (notif.type) {
                                "GOAL" -> MundialGreen.copy(alpha = 0.95f)
                                "VAR" -> MundialAmber.copy(alpha = 0.95f)
                                else -> MundialCyan.copy(alpha = 0.95f)
                            }
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (notif.type) {
                                        "GOAL" -> Icons.Default.SportsSoccer
                                        "VAR" -> Icons.Default.Tv
                                        else -> Icons.Default.Campaign
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = notif.title,
                                    color = Color.Black,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = notif.message,
                                    color = Color.Black.copy(alpha = 0.85f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Dialog for showing notifications history
            if (showNotificationsDialog) {
                NotificationsHistoryDialog(
                    notifications = notificationsList,
                    onDismiss = { showNotificationsDialog = false },
                    onClear = { viewModel.clearNotifications() }
                )
            }

            // Dialog for Match Details / Livetime timeline events
            selectedMatchForDetails?.let { match ->
                MatchDetailsDialog(
                    match = matches.firstOrNull { it.id == match.id } ?: match,
                    onDismiss = { selectedMatchForDetails = null },
                    onToggleAlert = { viewModel.toggleMatchAlert(match.id) }
                )
            }

            // Dialog for Triggering AI News Generation
            if (showAiGeneratorDialog) {
                AiGeneratorDialog(
                    onDismiss = { showAiGeneratorDialog = false },
                    onSubmit = { topic ->
                        viewModel.generateAiNewsForTopic(topic)
                        showAiGeneratorDialog = false
                    }
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// MATCHES TAB
// ----------------------------------------------------------------------------

@Composable
fun MatchesScreen(
    matches: List<MatchEntity>,
    viewModel: WorldCupViewModel,
    onMatchClick: (MatchEntity) -> Unit
) {
    val liveMatches = matches.filter { it.status == "LIVE" || it.status == "VAR_CHECK" }
    val otherMatches = matches.filter { it.status != "LIVE" && it.status != "VAR_CHECK" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("matches_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Simulation controller dashboard
        item {
            SimulationControllerCard(viewModel = viewModel)
        }

        // Live Matches Header
        if (liveMatches.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MundialPink)
                    )
                    Text(
                        text = "EN VIVO AHORA",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = MundialPink,
                        letterSpacing = 1.sp
                    )
                }
            }

            items(liveMatches) { match ->
                LiveMatchCard(match = match, onClick = { onMatchClick(match) })
            }
        }

        // Scheduled / Finished Matches Header
        item {
            Text(
                text = "CALENDARIO & RESULTADOS",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                letterSpacing = 1.sp
            )
        }

        if (otherMatches.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No hay más partidos disponibles.", color = TextSecondary)
                }
            }
        } else {
            items(otherMatches) { match ->
                StandardMatchCard(
                    match = match,
                    onClick = { onMatchClick(match) },
                    onToggleAlert = { viewModel.toggleMatchAlert(match.id) }
                )
            }
        }
    }
}

@Composable
fun SimulationControllerCard(viewModel: WorldCupViewModel) {
    val coroutineScope = rememberCoroutineScope()
    var isSimulatingStep by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, BorderColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Simulador del Mundial en Tiempo Real 🚀",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = MundialCyan
            )
            Text(
                text = "Prueba el sistema instantáneo de goles y revisión del VAR en vivo para el partido Brasil vs España que se juega hoy.",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (!isSimulatingStep) {
                            coroutineScope.launch {
                                isSimulatingStep = true
                                viewModel.advanceSimulationMinute()
                                isSimulatingStep = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MundialCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(40.dp).testTag("sim_advance_minute"),
                    enabled = !isSimulatingStep
                ) {
                    Text("Avanzar Minuto", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        viewModel.resetLiveMatchSimulation()
                    },
                    border = BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurfaceLight),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(40.dp).testTag("sim_reset_match")
                ) {
                    Text("Reiniciar Juego", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LiveMatchCard(
    match: MatchEntity,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "PulseEffect")
    val alphaColor by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (match.status == "VAR_CHECK") MundialAmber else MundialPink)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Live Status Line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (match.status == "VAR_CHECK") MundialAmber else MundialPink.copy(
                                    alpha = alphaColor
                                )
                            )
                    )
                    Text(
                        text = if (match.status == "VAR_CHECK") "VAR CHECKING" else "MINUTO ${match.minute}'",
                        color = if (match.status == "VAR_CHECK") MundialAmber else MundialPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = "${match.groupName} • ${match.stadiumName}",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            ColorSpacer()

            // Main Score Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team A
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = getTeamFlag(match.teamA), fontSize = 36.sp)
                    Text(
                        text = match.teamA,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Score Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkBackground),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${match.scoreA}",
                            color = if (match.status == "VAR_CHECK") MundialAmber else MundialPink,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = " - ",
                            color = TextSecondary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${match.scoreB}",
                            color = if (match.status == "VAR_CHECK") MundialAmber else MundialPink,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Team B
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = getTeamFlag(match.teamB), fontSize = 36.sp)
                    Text(
                        text = match.teamB,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // VAR Status Alert Row
            if (match.status == "VAR_CHECK") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MundialAmber.copy(alpha = 0.15f))
                        .padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = "VAR",
                            tint = MundialAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "DECISIÓN EN REVISIÓN DEL VAR: Verificando posible infracción...",
                            color = MundialAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Click Tip
            Text(
                text = "Presiona para ver eventos, alineación y estadísticas detalladas ➡️",
                fontSize = 10.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StandardMatchCard(
    match: MatchEntity,
    onClick: () -> Unit,
    onToggleAlert: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Group and Alert button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (match.status == "FINISHED") BorderColor else MundialCyan.copy(
                                    alpha = 0.15f
                                )
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (match.status == "FINISHED") "FINALIZADO" else "PROGRAMADO",
                            color = if (match.status == "FINISHED") TextSecondary else MundialCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = " • ${match.groupName} • ${match.matchDate} ${match.startTime}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // If upcoming, let user toggle notification alert
                if (match.status == "UPCOMING") {
                    IconButton(
                        onClick = { onToggleAlert() },
                        modifier = Modifier.size(24.dp).testTag("alert_button_${match.id}")
                    ) {
                        Icon(
                            imageVector = if (match.isAlertEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                            contentDescription = "Alertas",
                            tint = if (match.isAlertEnabled) MundialCyan else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Score Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Team A
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = getTeamFlag(match.teamA), fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                    Text(
                        text = match.teamA,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Score card block
                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkBackground)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (match.status == "UPCOMING") {
                        Text(
                            text = "VS",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "${match.scoreA} - ${match.scoreB}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Team B
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = match.teamB,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(text = getTeamFlag(match.teamB), fontSize = 24.sp)
                }
            }

            if (match.eventsText.isNotEmpty()) {
                val latestGoal = match.eventsText.split(";").lastOrNull { it.contains("GOAL") }
                if (latestGoal != null) {
                    val split = latestGoal.split("|")
                    if (split.size >= 4) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚽ ${split[0]}' ${split[2]} (${split[3]})",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// Helper spacer line
@Composable
fun ColorSpacer() {
    Divider(
        color = BorderColor,
        thickness = 1.dp,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

// Get beautiful country emoji flags
fun getTeamFlag(team: String): String {
    return when (team.trim()) {
        "México" -> "🇲🇽"
        "Canadá" -> "🇨🇦"
        "EE. UU." -> "🇺🇸"
        "Argentina" -> "🇦🇷"
        "Brasil" -> "🇧🇷"
        "España" -> "🇪🇸"
        "Francia" -> "🇫🇷"
        "Inglaterra" -> "🏴󠁧󠁢󠁥󠁮󠁧󠁿"
        "Uruguay" -> "🇺🇾"
        "Colombia" -> "🇨🇴"
        "Marruecos" -> "🇲🇦"
        "Ecuador" -> "🇪🇨"
        "Guinea" -> "🇬🇳"
        "Eslovaquia" -> "🇸🇰"
        "Corea del Sur" -> "🇰🇷"
        "Camerún" -> "🇨🇲"
        "Ucrania" -> "🇺🇦"
        "Polonia" -> "🇵🇱"
        "Arabia Saudita" -> "🇸🇦"
        "Japón" -> "🇯🇵"
        "Nigeria" -> "🇳🇬"
        "Italia" -> "🇮🇹"
        "Senegal" -> "🇸🇳"
        "Australia" -> "🇦🇺"
        else -> "🏳️"
    }
}

// ----------------------------------------------------------------------------
// STANDINGS TAB
// ----------------------------------------------------------------------------

@Composable
fun StandingsScreen(standings: List<GroupStandingEntity>) {
    val groups = standings.groupBy { it.groupName }.toList().sortedBy { it.first }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("standings_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(groups) { (groupName, teams) ->
            GroupStandingTable(groupName = groupName, teams = teams)
        }
    }
}

@Composable
fun GroupStandingTable(groupName: String, teams: List<GroupStandingEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Group Name Title
            Text(
                text = groupName.uppercase(),
                color = MundialCyan,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Header line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Equipo",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(3.5f)
                )
                Text(
                    text = "PJ",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "DG",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Pts",
                    color = MundialCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }

            // Render 4 teams in the group
            teams.forEachIndexed { idx, team ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Position and Flag and Name
                    Row(
                        modifier = Modifier.weight(3.5f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${idx + 1}",
                            color = if (idx < 2) MundialGreen else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.width(18.dp)
                        )
                        Text(
                            text = getTeamFlag(team.teamName),
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Text(
                            text = team.teamName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // PJ
                    Text(
                        text = "${team.played}",
                        color = Color.White,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    // DG
                    val sign = if (team.goalDifference > 0) "+" else ""
                    Text(
                        text = "$sign${team.goalDifference}",
                        color = if (team.goalDifference > 0) MundialGreen else if (team.goalDifference < 0) MundialPink else Color.White,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    // Pts
                    Text(
                        text = "${team.points}",
                        color = MundialCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (idx < teams.size - 1) {
                    Divider(color = BorderColor, thickness = 0.5.dp)
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// PLAYER STATS LEADERBOARD COPE
// ----------------------------------------------------------------------------

@Composable
fun PlayerScoresScreen(playerStats: List<PlayerStatsEntity>) {
    var selectedPlayer by remember { mutableStateOf<PlayerStatsEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("players_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 6.dp)) {
                Text(
                    text = "TABLA DE GOLEADORES",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Las estadísticas y promedios reales del Mundial actualizados cada segundo.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        itemsIndexed(playerStats) { idx, player ->
            PlayerLeaderboardRow(
                rank = idx + 1,
                player = player,
                onClick = { selectedPlayer = player }
            )
        }
    }

    selectedPlayer?.let { player ->
        PlayerDetailsCardDialog(player = player, onDismiss = { selectedPlayer = null })
    }
}

// Indexing helper extension for Compose items compatibility
fun <T> List<T>.indexed(): List<T> = this

@Composable
fun PlayerLeaderboardRow(
    rank: Int,
    player: PlayerStatsEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank Number
            Text(
                text = "$rank",
                color = if (rank == 1) MundialCyan else if (rank == 2) MundialPink else TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.Center
            )

            // Team Flag
            Text(
                text = getTeamFlag(player.team),
                fontSize = 24.sp,
                modifier = Modifier.padding(end = 10.dp)
            )

            // Name & Team
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "${player.team} • ${player.position}",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            // Score metrics
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Goals
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${player.goals}",
                        color = MundialGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "GOLES",
                        color = TextSecondary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Rating
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MundialCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "★ %.1f".format(player.rating),
                        color = MundialCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// STADIUMS TAB
// ----------------------------------------------------------------------------

@Composable
fun StadiumsScreen(stadiums: List<StadiumEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("stadiums_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 6.dp)) {
                Text(
                    text = "SEDES & ESTADIOS REALES",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Conoce las catedrales del fútbol mundial de Canadá, Estados Unidos y México.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        items(stadiums) { stadium ->
            StadiumCard(stadium = stadium)
        }
    }
}

@Composable
fun StadiumCard(stadium: StadiumEntity) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isExpanded) MundialCyan else Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Image/Icon and Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BorderColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MundialCyan
                        )
                    }

                    Column {
                        Text(
                            text = stadium.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${stadium.city}, ${stadium.country}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Cap: ${stadium.capacity}",
                        color = OnSurfaceLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Description and key matches
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(color = BorderColor, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = stadium.description,
                        color = OnSurfaceLight,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Partidos Destacados:",
                        color = MundialCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    stadium.keyMatches.split(";").forEach { match ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(text = "•", color = MundialCyan, fontSize = 12.sp)
                            Text(text = match.trim(), color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            if (!isExpanded) {
                Text(
                    text = "Toca para ver detalles de los partidos programados aquí ⬇️",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 8.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// NEWS TAB (GEMINI POWERED)
// ----------------------------------------------------------------------------

@Composable
fun NewsScreen(
    newsList: List<NewsEntity>,
    isGenerating: Boolean,
    generationError: String?,
    onAiClick: () -> Unit,
    onClearClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("news_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "REDACCIÓN DE NOTICIAS AL MINUTO",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Cobertores de prensa directos desde las sedes del Mundial. Genera nuevos reportajes de prensa con Inteligencia Artificial utilizando Gemini.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAiClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MundialCyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.3f).height(42.dp).testTag("generate_ai_news_btn"),
                        enabled = !isGenerating
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Text("Pedir primicia a la IA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = onClearClick,
                        border = BorderStroke(1.dp, BorderColor),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurfaceLight),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(0.7f).height(42.dp)
                    ) {
                        Text("Limpiar IA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (generationError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Error de conexión: $generationError",
                        color = MundialPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (isGenerating) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MundialCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Redactando artículo en vivo utilizando Gemini 3.5 Flash...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = OnSurfaceLight
                        )
                    }
                }
            }
        }

        items(newsList) { report ->
            NewsCard(report = report)
        }
    }
}

@Composable
fun NewsCard(report: NewsEntity) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        border = if (report.isAiGenerated) BorderStroke(1.dp, MundialCyan) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (report.isAiGenerated) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MundialCyan)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                            Text("EDITORIAL IA", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(BorderColor)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("NACIÓN DEPORTIVA", color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }

                Text(
                    text = "Publicado hace unos minutos",
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = report.title,
                color = if (report.isAiGenerated) MundialCyan else Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isExpanded) report.content else report.excerpt,
                color = OnSurfaceLight,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            if (!isExpanded) {
                Text(
                    text = "Toca para leer el artículo completo ➡️",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// TIMELINE EVENTS & DETAILS DIALOGS
// ----------------------------------------------------------------------------

@Composable
fun MatchDetailsDialog(
    match: MatchEntity,
    onDismiss: () -> Unit,
    onToggleAlert: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = BorderColor)
            ) {
                Text("Cerrar", color = Color.White)
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = match.stage.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = MundialCyan
                )
                Text(
                    text = "Detalles del Partido",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Stadium and Group info
                Text(
                    text = "${match.groupName} • ${match.stadiumName}",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Score block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = getTeamFlag(match.teamA), fontSize = 38.sp)
                        Text(text = match.teamA, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkBackground),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (match.status == "UPCOMING") "VS" else "${match.scoreA} - ${match.scoreB}",
                            color = MundialCyan,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = getTeamFlag(match.teamB), fontSize = 38.sp)
                        Text(text = match.teamB, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                // Alert details toggle
                if (match.status == "UPCOMING") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MundialCyan.copy(alpha = 0.1f))
                            .clickable { onToggleAlert() }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = MundialCyan)
                            Column {
                                Text("Alertas de Partido", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Avísame al comenzar y con cada gol", color = TextSecondary, fontSize = 10.sp)
                            }
                        }

                        Switch(
                            checked = match.isAlertEnabled,
                            onCheckedChange = { onToggleAlert() },
                            colors = SwitchDefaults.colors(checkedThumbColor = MundialCyan)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Events Timeline Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.History, contentDescription = null, tint = MundialCyan, modifier = Modifier.size(16.dp))
                    Text(
                        text = " CRONOLOGÍA DE EVENTOS",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }

                Divider(color = BorderColor, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                val eventsList = match.eventsText.split(";").filter { it.isNotEmpty() }
                if (eventsList.isEmpty()) {
                    Text(
                        text = "El partido aún no ha comenzado. ¡El cronómetro en tiempo real se iniciará a las ${match.startTime}!",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    eventsList.forEach { ev ->
                        val parts = ev.split("|")
                        if (parts.size >= 5) {
                            val time = parts[0]
                            val type = parts[1]
                            val player = parts[2]
                            val team = parts[3]
                            val detail = parts[4]

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "$time'",
                                    color = MundialCyan,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(32.dp)
                                )

                                Icon(
                                    imageVector = when (type) {
                                        "GOAL" -> Icons.Default.SportsSoccer
                                        "VAR_CHECK" -> Icons.Default.Tv
                                        "YELLOW_CARD" -> Icons.Default.Book
                                        else -> Icons.Default.Info
                                    },
                                    contentDescription = null,
                                    tint = when (type) {
                                        "GOAL" -> MundialGreen
                                        "VAR_CHECK" -> MundialAmber
                                        "YELLOW_CARD" -> MundialAmber
                                        else -> MundialCyan
                                    },
                                    modifier = Modifier.size(16.dp).padding(horizontal = 2.dp)
                                )

                                Column(modifier = Modifier.padding(start = 10.dp)) {
                                    Text(
                                        text = "$player ($team) • $detail",
                                        color = OnSurfaceLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun NotificationsHistoryDialog(
    notifications: List<NotificationEntity>,
    onDismiss: () -> Unit,
    onClear: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = BorderColor)) {
                Text("Cerrar")
            }
        },
        dismissButton = {
            if (notifications.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text("Limpiar Todo", color = MundialPink)
                }
            }
        },
        title = {
            Text(
                text = "Historial del VAR y Goles 🚩",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        },
        text = {
            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No hay notificaciones en tiempo real todavía.", color = TextSecondary, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications) { notif ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkCard)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = when (notif.type) {
                                        "GOAL" -> Icons.Default.SportsSoccer
                                        "VAR" -> Icons.Default.Tv
                                        else -> Icons.Default.Info
                                    },
                                    contentDescription = null,
                                    tint = when (notif.type) {
                                        "GOAL" -> MundialGreen
                                        "VAR" -> MundialAmber
                                        else -> MundialCyan
                                    },
                                    modifier = Modifier.size(20.dp)
                                )

                                Column {
                                    Text(text = notif.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                    Text(text = notif.message, color = OnSurfaceLight, fontSize = 11.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun PlayerDetailsCardDialog(
    player: PlayerStatsEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MundialCyan, contentColor = Color.Black)) {
                Text("Listo", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = getTeamFlag(player.team), fontSize = 28.sp)
                Column {
                    Text(text = player.name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Text(text = "${player.team} • ${player.position}", color = TextSecondary, fontSize = 11.sp)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Divider(color = BorderColor, thickness = 1.dp, modifier = Modifier.padding(bottom = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatCard(label = "GOLES", value = "${player.goals}", color = MundialGreen, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    StatCard(label = "ASISTENCIAS", value = "${player.assists}", color = MundialCyan, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatCard(label = "PARTIDOS", value = "${player.matchesPlayed}", color = OnSurfaceLight, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    StatCard(label = "CALIFICACIÓN", value = "★ %.2f".format(player.rating), color = MundialAmber, modifier = Modifier.weight(1f))
                }
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AiGeneratorDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    val presets = listOf(
        "Duelo entre Brasil y España",
        "Kylian Mbappé y su gran debut",
        "El legendario Estadio Azteca",
        "VAR y tecnologías en el Mundial 2026"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (textInput.isNotEmpty()) {
                        onSubmit(textInput)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MundialCyan, contentColor = Color.Black),
                enabled = textInput.isNotEmpty()
            ) {
                Text("Redactar con IA", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        },
        title = {
            Text(text = "Preguntar a la Redacción IA", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Escribe cualquier tema o selecciona uno rápido para que Gemini redacte una noticia oficial del Mundial al instante:",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Ej: Gran debut de Argentina con Messi...", color = TextSecondary, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("ai_news_prompt_input"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DarkCard,
                        unfocusedContainerColor = DarkCard,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "Sugerencias rápidas:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MundialCyan)
                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    presets.forEach { text ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(BorderColor)
                                .clickable { textInput = text }
                                .padding(8.dp)
                        ) {
                            Text(text = text, color = OnSurfaceLight, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        },
        containerColor = DarkSurface
    )
}
