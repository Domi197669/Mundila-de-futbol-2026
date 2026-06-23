package com.example.data

object PrepopulationData {

    fun getStadiums(): List<StadiumEntity> {
        return listOf(
            StadiumEntity(
                id = "azteca",
                name = "Estadio Azteca",
                city = "Ciudad de México",
                country = "México",
                capacity = "87,523",
                description = "El legendario templo del fútbol mundial, el único estadio en albergar dos finales de la Copa del Mundo (1970 y 1986). Histórico, pasional e imponente.",
                keyMatches = "Partido Inaugural (México vs Eslovaquia); Octavos de Final; Cuartos de Final"
            ),
            StadiumEntity(
                id = "sofi",
                name = "SoFi Stadium",
                city = "Los Ángeles",
                country = "EE. UU.",
                capacity = "70,240",
                description = "La obra maestra de la arquitectura deportiva moderna de mil millones de dólares. Cuenta con una pantalla de doble vista suspendida de 360 grados única en el mundo.",
                keyMatches = "EE. UU. vs Camerún (Fase de Grupos); Dieciseisavos de Final"
            ),
            StadiumEntity(
                id = "metlife",
                name = "MetLife Stadium",
                city = "Nueva York / Nueva Jersey",
                country = "EE. UU.",
                capacity = "82,500",
                description = "El coloso de East Rutherford, seleccionado para ser la sede de la Gran Final de la Copa del Mundo de la FIFA 2026 el 19 de julio.",
                keyMatches = "Argentina vs Arabia Saudita; Gran Final de la Copa del Mundo 2026"
            ),
            StadiumEntity(
                id = "mercedes",
                name = "Mercedes-Benz Stadium",
                city = "Atlanta",
                country = "EE. UU.",
                capacity = "71,000",
                description = "Una maravilla con techo retráctil de pétalos y una pantalla gigante de halo circular. Famoso por su increíble atmósfera futurista.",
                keyMatches = "Brasil vs España (En Vivo); Semifinal de Copa del Mundo"
            ),
            StadiumEntity(
                id = "bcplace",
                name = "BC Place",
                city = "Vancouver",
                country = "Canadá",
                capacity = "54,500",
                description = "El principal estadio del oeste de Canadá, ubicado en la hermosa costa de Vancouver, con techo móvil y césped de última generación.",
                keyMatches = "Canadá vs Marruecos; Dieciseisavos de Final"
            ),
            StadiumEntity(
                id = "bmo",
                name = "BMO Field",
                city = "Toronto",
                country = "Canadá",
                capacity = "45,736",
                description = "Hogar nacional del fútbol canadiense a orillas del Lago Ontario, ampliado para albergar a los fanáticos de todo el mundo.",
                keyMatches = "Canadá vs Corea del Sur; Fase de Grupos"
            ),
            StadiumEntity(
                id = "akron",
                name = "Estadio Akron",
                city = "Guadalajara",
                country = "México",
                capacity = "48,071",
                description = "Un estadio moderno diseñado con forma de un volcán coronado por una nube, conocido por su perfecta visibilidad de juego.",
                keyMatches = "Uruguay vs Ucrania; Fase de Grupos"
            ),
            StadiumEntity(
                id = "bbva",
                name = "Estadio BBVA",
                city = "Monterrey",
                country = "México",
                capacity = "53,500",
                description = "El 'Gigante de Acero', famoso por sus espectaculares vistas hacia la emblemática cordillera del Cerro de la Silla.",
                keyMatches = "Colombia vs Corea del Sur; Fase de Grupos"
            )
        )
    }

    fun getInitialMatches(): List<MatchEntity> {
        return listOf(
            MatchEntity(
                id = "match1",
                teamA = "México",
                teamB = "Eslovaquia",
                scoreA = 2,
                scoreB = 1,
                status = "FINISHED",
                startTime = "17:00",
                matchDate = "11 Jun",
                groupName = "Grupo A",
                stage = "Fase de Grupos",
                stadiumName = "Estadio Azteca",
                eventsText = "12|GOAL|Santi Giménez|México|Golazo de cabeza tras centro de Lozano;43|GOAL|Robert Bozenik|Eslovaquia|Remate cruzado tras un error defensivo;75|GOAL|Hirving Lozano|México|Remate potente de fuera del área imparable;82|VAR_CHECK|VAR Incidente|VAR|Se revisó penal a favor de Eslovaquia, decisión: NO PENAL",
                isAlertEnabled = false
            ),
            MatchEntity(
                id = "match2",
                teamA = "Canadá",
                teamB = "Corea del Sur",
                scoreA = 1,
                scoreB = 0,
                status = "FINISHED",
                startTime = "20:00",
                matchDate = "11 Jun",
                groupName = "Grupo B",
                stage = "Fase de Grupos",
                stadiumName = "BMO Field",
                eventsText = "68|GOAL|Jonathan David|Canadá|Definición cruzada ante la salida del arquero surcoreano;89|YELLOW_CARD|Alphonso Davies|Canadá|Falta táctica en contraataque",
                isAlertEnabled = false
            ),
            MatchEntity(
                id = "match3",
                teamA = "EE. UU.",
                teamB = "Camerún",
                scoreA = 3,
                scoreB = 1,
                status = "FINISHED",
                startTime = "18:00",
                matchDate = "12 Jun",
                groupName = "Grupo C",
                stage = "Fase de Grupos",
                stadiumName = "SoFi Stadium",
                eventsText = "19|GOAL|Christian Pulisic|EE. UU.|Cobro magistral de penal al ángulo izquierdo;34|GOAL|Bryan Mbeumo|Camerún|Cabezazo certero tras un tiro de esquina;55|GOAL|Folarin Balogun|EE. UU.|Media vuelta dentro del área directo al arco;77|VAR_CHECK|VAR Incidente|Camerún|GOL ANULADO a Camerún por fuera de juego de Choupo-Moting después de revisión del VAR;88|GOAL|Timothy Weah|EE. UU.|Asistencia fantástica de Pulisic para empujar la pelota",
                isAlertEnabled = false
            ),
            MatchEntity(
                id = "match4",
                teamA = "Argentina",
                teamB = "Arabia Saudita",
                scoreA = 2,
                scoreB = 0,
                status = "FINISHED",
                startTime = "15:00",
                matchDate = "13 Jun",
                groupName = "Grupo D",
                stage = "Fase de Grupos",
                stadiumName = "MetLife Stadium",
                eventsText = "24|GOAL|Lionel Messi|Argentina|Definición sutil al poste cambiado en jugada colectiva;41|VAR_CHECK|VAR Incidente|Argentina|Penal confirmado por el VAR para Argentina por mano intencional, Messi falla tiro libre desviado por el arquero;60|GOAL|Lautaro Martínez|Argentina|Gol a quemarropa con asistencia de Rodrigo De Paul",
                isAlertEnabled = false
            ),
            // Live match (playing right now)
            MatchEntity(
                id = "match5",
                teamA = "Brasil",
                teamB = "España",
                scoreA = 1,
                scoreB = 1,
                status = "LIVE",
                startTime = "08:30", // Matches the local timing June 14, 08:56 (approx 26 min elapsed in live simulated loop!)
                matchDate = "14 Jun",
                groupName = "Grupo E",
                stage = "Fase de Grupos",
                stadiumName = "Mercedes-Benz Stadium",
                eventsText = "15|GOAL|Lamine Yamal|España|Recorte espectacular hacia el centro y remate al segundo palo con la zurda;38|GOAL|Vinícius Júnior|Brasil|Carrera supersónica por la izquierda y definición exquisita por abajo del arquero",
                isAlertEnabled = true,
                isLiveSimulated = true,
                minute = 76
            ),
            // Upcoming matches
            MatchEntity(
                id = "match6",
                teamA = "Francia",
                teamB = "Polonia",
                scoreA = 0,
                scoreB = 0,
                status = "UPCOMING",
                startTime = "15:00",
                matchDate = "15 Jun",
                groupName = "Grupo D",
                stage = "Fase de Grupos",
                stadiumName = "AT&T Stadium",
                eventsText = "",
                isAlertEnabled = true
            ),
            MatchEntity(
                id = "match7",
                teamA = "Inglaterra",
                teamB = "Senegal",
                scoreA = 0,
                scoreB = 0,
                status = "UPCOMING",
                startTime = "18:00",
                matchDate = "15 Jun",
                groupName = "Grupo F",
                stage = "Fase de Grupos",
                stadiumName = "Hard Rock Stadium",
                eventsText = "",
                isAlertEnabled = false
            ),
            MatchEntity(
                id = "match8",
                teamA = "Uruguay",
                teamB = "Ucrania",
                scoreA = 0,
                scoreB = 0,
                status = "UPCOMING",
                startTime = "21:00",
                matchDate = "16 Jun",
                groupName = "Grupo C",
                stage = "Fase de Grupos",
                stadiumName = "Estadio Akron",
                eventsText = "",
                isAlertEnabled = false
            ),
            MatchEntity(
                id = "match9",
                teamA = "Colombia",
                teamB = "Marruecos",
                scoreA = 0,
                scoreB = 0,
                status = "UPCOMING",
                startTime = "14:00",
                matchDate = "17 Jun",
                groupName = "Grupo B",
                stage = "Fase de Grupos",
                stadiumName = "BC Place",
                eventsText = "",
                isAlertEnabled = false
            )
        )
    }

    fun getInitialPlayerStats(): List<PlayerStatsEntity> {
        return listOf(
            PlayerStatsEntity(name = "Lionel Messi", team = "Argentina", position = "Delantero (DC)", goals = 1, assists = 1, matchesPlayed = 1, rating = 8.8),
            PlayerStatsEntity(name = "Christian Pulisic", team = "EE. UU.", position = "Extremo Izquierdo (EI)", goals = 1, assists = 1, matchesPlayed = 1, rating = 8.5),
            PlayerStatsEntity(name = "Lamine Yamal", team = "España", position = "Extremo Derecho (ED)", goals = 1, assists = 0, matchesPlayed = 1, rating = 8.2),
            PlayerStatsEntity(name = "Vinícius Júnior", team = "Brasil", position = "Extremo Izquierdo (EI)", goals = 1, assists = 0, matchesPlayed = 1, rating = 8.0),
            PlayerStatsEntity(name = "Santiago Giménez", team = "México", position = "Centro Delantero (DC)", goals = 1, assists = 0, matchesPlayed = 1, rating = 7.9),
            PlayerStatsEntity(name = "Jonathan David", team = "Canadá", position = "Centro Delantero (DC)", goals = 1, assists = 0, matchesPlayed = 1, rating = 7.8),
            PlayerStatsEntity(name = "Hirving Lozano", team = "México", position = "Extremo Derecho (ED)", goals = 1, assists = 1, matchesPlayed = 1, rating = 8.0),
            PlayerStatsEntity(name = "Folarin Balogun", team = "EE. UU.", position = "Centro Delantero (DC)", goals = 1, assists = 0, matchesPlayed = 1, rating = 7.6),
            PlayerStatsEntity(name = "Robert Bozenik", team = "Eslovaquia", position = "Delantero (DC)", goals = 1, assists = 0, matchesPlayed = 1, rating = 7.2)
        )
    }

    fun getInitialStandings(): List<GroupStandingEntity> {
        return listOf(
            // Grupo A: México, Ecuador, Guinea, Eslovaquia (México played 1, won 1. Eslovaquia played 1, lost 1)
            GroupStandingEntity(groupName = "Grupo A", teamName = "México", played = 1, won = 1, drawn = 0, lost = 0, goalsFor = 2, goalsAgainst = 1, points = 3, goalDifference = 1),
            GroupStandingEntity(groupName = "Grupo A", teamName = "Ecuador", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo A", teamName = "Guinea", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo A", teamName = "Eslovaquia", played = 1, won = 0, drawn = 0, lost = 1, goalsFor = 1, goalsAgainst = 2, points = 0, goalDifference = -1),

            // Grupo B: Canadá, Colombia, Marruecos, Corea del Sur (Canadá played 1, won 1. Corea played 1, lost 1)
            GroupStandingEntity(groupName = "Grupo B", teamName = "Canadá", played = 1, won = 1, drawn = 0, lost = 0, goalsFor = 1, goalsAgainst = 0, points = 3, goalDifference = 1),
            GroupStandingEntity(groupName = "Grupo B", teamName = "Colombia", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo B", teamName = "Marruecos", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo B", teamName = "Corea del Sur", played = 1, won = 0, drawn = 0, lost = 1, goalsFor = 0, goalsAgainst = 1, points = 0, goalDifference = -1),

            // Grupo C: EE. UU., Uruguay, Camerún, Ucrania (EE. UU. played 1, won 1. Camerún played 1, lost 1)
            GroupStandingEntity(groupName = "Grupo C", teamName = "EE. UU.", played = 1, won = 1, drawn = 0, lost = 0, goalsFor = 3, goalsAgainst = 1, points = 3, goalDifference = 2),
            GroupStandingEntity(groupName = "Grupo C", teamName = "Uruguay", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo C", teamName = "Ucrania", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo C", teamName = "Camerún", played = 1, won = 0, drawn = 0, lost = 1, goalsFor = 1, goalsAgainst = 3, points = 0, goalDifference = -2),

            // Grupo D: Argentina, Francia, Polonia, Arabia Saudita
            GroupStandingEntity(groupName = "Grupo D", teamName = "Argentina", played = 1, won = 1, drawn = 0, lost = 0, goalsFor = 2, goalsAgainst = 0, points = 3, goalDifference = 2),
            GroupStandingEntity(groupName = "Grupo D", teamName = "Francia", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo D", teamName = "Polonia", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo D", teamName = "Arabia Saudita", played = 1, won = 0, drawn = 0, lost = 1, goalsFor = 0, goalsAgainst = 2, points = 0, goalDifference = -2),

            // Grupo E: Brasil, España, Japón, Nigeria (Live simulator will affect Brasil & España!)
            GroupStandingEntity(groupName = "Grupo E", teamName = "Brasil", played = 1, won = 0, drawn = 1, lost = 0, goalsFor = 1, goalsAgainst = 1, points = 1, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo E", teamName = "España", played = 1, won = 0, drawn = 1, lost = 0, goalsFor = 1, goalsAgainst = 1, points = 1, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo E", teamName = "Japón", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0),
            GroupStandingEntity(groupName = "Grupo E", teamName = "Nigeria", played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0, goalDifference = 0)
        )
    }

    fun getInitialNews(): List<NewsEntity> {
        return listOf(
            NewsEntity(
                title = "Histórico arranque del Mundial 2026 en el Estadio Azteca",
                excerpt = "La Selección Mexicana debuta con victoria impecable ante Eslovaquia ante un estadio totalmente repleto de aficionados pintados de verde y rojo.",
                content = "La Copa del Mundo de la FIFA 2026 comenzó con una fiesta espectacular de luces y danzas tradicionales en la Ciudad de México. Ante más de 87,000 fanáticos, Santi Giménez encaminó la victoria mexicana anotando un espectacular gol de cabeza al minuto 12. Pese al empate momentáneo de la visita, Hirving Lozano sacudió las redes con un cañonazo imparable para decretar el ansiado 2-1 final y regalarle la primera victoria al país anfitrión.",
                timestamp = System.currentTimeMillis() - 3600000 * 48 // 2 days ago
            ),
            NewsEntity(
                title = "Sofi Stadium deslumbra por su modernidad arquitectónica",
                excerpt = "Fanáticos de todo el mundo elogian el recinto de Los Ángeles tras el triunfo inaugural de Estados Unidos sobre Camerún por el Grupo C.",
                content = "Con su imponente pantalla gigante 'The Oculus', el SoFi Stadium brindó una experiencia inmersiva sin precedentes en el fútbol mundial. La emoción vibró con todo tras la ráfaga de buen juego de la selección estadounidense y su capitán Christian Pulisic, quien tras anotar de penal, asistió espectacularmente para el gol del definitivo 3-1. Exjugadores coinciden en que este estadio marca un hito histórico de infraestructura.",
                timestamp = System.currentTimeMillis() - 3600000 * 24 // 1 day ago
            ),
            NewsEntity(
                title = "Messi guía a Argentina a paso firme en Nueva York",
                excerpt = "Argentina supera un combativo Arabia Saudita en el MetLife Stadium con gol de penal de Lionel Messi ante miles de camisetas albicelestes.",
                content = "La escuadra campeona del mundo comenzó con solidez su revalidación mundialista en el imponente MetLife Stadium de Nueva Jersey. Lionel Messi frotó la lámpara y anotó con clase el primer tanto desde el manchón penal al minuto 24. Pese a que el arquero saudita le detuvo un disparo posterior de penal confirmado por el VAR, el 'Toro' Lautaro Martínez sentenció el encuentro 2-0 a favor de la albiceleste.",
                timestamp = System.currentTimeMillis() - 3600000 * 12 // 12 hours ago
            )
        )
    }
}
