package com.example.api

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    suspend fun generateNews(topic: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Safety Fallback check: if API key is blank or placeholder, simulate locally
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER") || apiKey.startsWith("YOUR")) {
            return@withContext simulateAiNews(topic)
        }

        val prompt = """
            Eres un reconocido periodista deportivo de la FIFA para el Mundial 2026. 
            Escribe una noticia de prensa vibrante y emocionante sobre el siguiente tema: "$topic".
            El reporte debe ser profesional, detallar tácticas ficticias pero realistas, jugadas clave del partido y declaraciones imaginarias de entrenadores.
            Escribe en español, con un título claro al inicio en la primera línea precedido por "TÍTULO: " y luego de un doble salto de línea redacta el artículo de 2-3 párrafos cortos de lectura rápida.
        """.trimIndent()

        try {
            // Build request JSON using standard org.json.JSONObject for full portability
            val partObj = JSONObject().put("text", prompt)
            val partsArr = JSONArray().put(partObj)
            val contentObj = JSONObject().put("parts", partsArr)
            val contentsArr = JSONArray().put(contentObj)
            val requestBodyJson = JSONObject().put("contents", contentsArr)

            val requestBodyOkHttp = requestBodyJson.toString().toRequestBody("application/json".toMediaType())
            val requestUrl = "${BASE_URL}v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(requestUrl)
                .post(requestBodyOkHttp)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "Error del Servidor (${response.code}): ${response.message}\n\n${simulateAiNews(topic)}"
                }
                val responseBodyStr = response.body?.string() ?: ""
                val jsonObj = JSONObject(responseBodyStr)
                val candidates = jsonObj.optJSONArray("candidates")
                val text = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")

                if (!text.isNullOrBlank()) {
                    return@withContext text
                } else {
                    return@withContext simulateAiNews(topic)
                }
            }
        } catch (e: Exception) {
            return@withContext "Error de red: ${e.localizedMessage}\n\n${simulateAiNews(topic)}"
        }
    }

    private fun simulateAiNews(topic: String): String {
        return when {
            topic.contains("Brasil") || topic.contains("España") -> """
                TÍTULO: ¡Duelo de Titanes en Atlanta! Brasil y España firman tablas en un choque electrizante
                
                El Mercedes-Benz Stadium fue testigo de uno de los mejores encuentros en lo que va de esta Copa del Mundo 2026. Brasil y España empataron 1-1 en un partido de ida y vuelta que rozó la perfección táctica. Lamine Yamal abrió la cuenta para 'La Roja' con una genialidad individual que coronó con un disparo al segundo poste, consagrándose como el jugador más joven en marcar en esta edición.
                
                Sin embargo, la 'Canarinha' no se quedó de brazos cruzados. Comandados por un Vinícius Júnior desatado, Brasil adelantó líneas y consiguió el empate gracias a una cabalgada individual por sector izquierdo que dejó inmóviles a los centrales españoles antes de definir por debajo de las piernas del arquero. El silbante anuló un gol polémico tras consultar el VAR por posible mano previa, desatando la locura en los bancos de suplentes. Un empate justo para dos favoritos de esta Copa del Mundo.
            """.trimIndent()
            
            topic.contains("Francia") || topic.contains("Mbappé") -> """
                TÍTULO: Kylian Mbappé amenaza el debut de Polonia en Dallas antes de iniciar el partido
                
                El vestuario de Francia respira optimismo de cara a su esperado debut contra Polonia en el monumental AT&T Stadium. Kylian Mbappé comandará el tridente de ataque de 'Les Bleus' en busca de cosechar los primeros tres puntos en el exigente Grupo D. 
                
                Por otro lado, Robert Lewandowski liderará la resistencia polaca. Se reporta que el cuerpo técnico galo ha ensayado rigurosamente contragolpes rápidos y disparos de media distancia para derribar la muralla que históricamente planta el combinado de Polonia. El encuentro promete estallar las taquillas y encender las pantallas de millones de aficionados alrededor del planeta.
            """.trimIndent()
            
            else -> """
                TÍTULO: Alerta en el Mundial 2026: Los favoritos pisan fuerte en Norteamérica
                
                La expectativa general del certamen supera todo lo imaginado por la FIFA. Tras el arranque del certamen en el Estadio Azteca y los imponentes choques de fase de grupos, los gigantes de América y Europa ya perfilan sus mejores tácticas y estrategias para asegurar la clasificación directa.
                
                El comité del VAR ha destacado que las decisiones tecnológicas se están procesando en menos de 45 segundos promedio, un récord que minimiza las protestas y eleva la fluidez de cada cotejo real. Las estadísticas demuestran un incremento del 14% en promedio de gol por partido respecto a la edición pasada, impulsando el júbilo de la afición.
            """.trimIndent()
        }
    }
}
