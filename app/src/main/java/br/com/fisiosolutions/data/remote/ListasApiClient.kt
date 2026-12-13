package br.com.fisiosolutions.data.remote

import br.com.fisiosolutions.domain.model.Exercise
import br.com.fisiosolutions.domain.model.ExercisePlaylist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class RecommendedExerciseDto(
    val numericId: Int,
    val motivoRecomendacao: String
)

class ListasApiClient(
    private var baseUrl: String = "http://10.0.2.2:5002/api/listas",
    private var exerciciosBaseUrl: String = "http://10.0.2.2:5002/api/exercicios"
) {

    fun setBaseUrl(url: String) {
        this.baseUrl = url.trimEnd('/')
    }

    // ==========================================
    // CRUD DE PLAYLISTS DO USUÁRIO (0..N)
    // ==========================================

    suspend fun getPlaylists(
        usuarioId: Int?,
        token: String? = null
    ): List<ExercisePlaylist>? = withContext(Dispatchers.IO) {
        try {
            val url = if (usuarioId != null && usuarioId > 0) {
                "$baseUrl?usuarioId=$usuarioId"
            } else {
                baseUrl
            }
            val response = executeRequest(url, "GET", null, token = token, timeoutMs = 6000)
            if (response.code in 200..299) {
                val trimmed = response.body.trim()
                if (trimmed.startsWith("[")) {
                    val arr = JSONArray(trimmed)
                    val playlists = mutableListOf<ExercisePlaylist>()
                    for (i in 0 until arr.length()) {
                        playlists.add(parsePlaylist(arr.getJSONObject(i), usuarioId ?: 0))
                    }
                    playlists
                } else if (trimmed.startsWith("{")) {
                    // Compatibilidade caso retorne um único objeto ListaUsuarioDto
                    val obj = JSONObject(trimmed)
                    val id = obj.optInt("id", obj.optInt("Id", 0))
                    if (id > 0) listOf(parsePlaylist(obj, usuarioId ?: 0)) else emptyList()
                } else {
                    emptyList()
                }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createPlaylist(
        nomeLista: String,
        usuarioId: Int?,
        exercicioInicialId: Int? = null,
        token: String? = null
    ): ExercisePlaylist? = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("nomeLista", nomeLista.trim())
                if (usuarioId != null && usuarioId > 0) {
                    put("usuarioId", usuarioId)
                }
                if (exercicioInicialId != null && exercicioInicialId > 0) {
                    put("exercicioInicialId", exercicioInicialId)
                }
            }
            val response = executeRequest("$baseUrl/playlist", "POST", json.toString(), token = token)
            if (response.code in 200..299) {
                parsePlaylist(JSONObject(response.body), usuarioId ?: 0)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updatePlaylist(
        playlistId: Int,
        nomeLista: String,
        usuarioId: Int?,
        token: String? = null
    ): ExercisePlaylist? = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("nomeLista", nomeLista.trim())
            }
            val url = if (usuarioId != null && usuarioId > 0) {
                "$baseUrl/$playlistId?usuarioId=$usuarioId"
            } else {
                "$baseUrl/$playlistId"
            }
            val response = executeRequest(url, "PUT", json.toString(), token = token)
            if (response.code in 200..299) {
                parsePlaylist(JSONObject(response.body), usuarioId ?: 0)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deletePlaylist(
        playlistId: Int,
        usuarioId: Int?,
        token: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = if (usuarioId != null && usuarioId > 0) {
                "$baseUrl/$playlistId?usuarioId=$usuarioId"
            } else {
                "$baseUrl/$playlistId"
            }
            val response = executeRequest(url, "DELETE", null, token = token)
            response.code in 200..299
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addExerciseToPlaylist(
        playlistId: Int,
        exercicioId: Int,
        usuarioId: Int?,
        token: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("playlistId", playlistId)
                put("exercicioId", exercicioId)
                if (usuarioId != null && usuarioId > 0) {
                    put("usuarioId", usuarioId)
                }
            }
            val response = executeRequest("$baseUrl/$playlistId/itens", "POST", json.toString(), token = token)
            response.code in 200..299
        } catch (e: Exception) {
            false
        }
    }

    suspend fun removeExerciseFromPlaylist(
        playlistId: Int,
        exercicioId: Int,
        usuarioId: Int?,
        token: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = if (usuarioId != null && usuarioId > 0) {
                "$baseUrl/$playlistId/itens/$exercicioId?usuarioId=$usuarioId"
            } else {
                "$baseUrl/$playlistId/itens/$exercicioId"
            }
            val response = executeRequest(url, "DELETE", null, token = token)
            response.code in 200..299
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // CONSULTA E RECOMENDAÇÃO DE EXERCÍCIOS
    // ==========================================

    suspend fun recommendExercisesByComplaint(
        queixa: String,
        usuarioId: Int?,
        token: String? = null
    ): List<RecommendedExerciseDto> = withContext(Dispatchers.IO) {
        try {
            val encodedQueixa = URLEncoder.encode(queixa.trim(), "UTF-8")
            val url = if (usuarioId != null && usuarioId > 0) {
                "$exerciciosBaseUrl/recomendar?queixa=$encodedQueixa&usuarioId=$usuarioId"
            } else {
                "$exerciciosBaseUrl/recomendar?queixa=$encodedQueixa"
            }

            val response = executeRequest(url, "GET", null, token = token, timeoutMs = 10000)
            if (response.code in 200..299) {
                val arr = JSONArray(response.body)
                val result = mutableListOf<RecommendedExerciseDto>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.optInt("id", obj.optInt("Id", 0))
                    val motivo = obj.optString("motivoRecomendacao", obj.optString("MotivoRecomendacao", ""))
                    if (id > 0) {
                        result.add(RecommendedExerciseDto(numericId = id, motivoRecomendacao = motivo))
                    }
                }
                result
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllExercises(
        usuarioId: Int? = null,
        token: String? = null
    ): List<Exercise> = withContext(Dispatchers.IO) {
        try {
            val url = if (usuarioId != null && usuarioId > 0) {
                "$exerciciosBaseUrl?usuarioId=$usuarioId"
            } else {
                exerciciosBaseUrl
            }
            val response = executeRequest(url, "GET", null, token = token, timeoutMs = 8000)
            if (response.code in 200..299) {
                val list = mutableListOf<Exercise>()
                val array = JSONArray(response.body)
                for (i in 0 until array.length()) {
                    val parsed = parseExercise(array.getJSONObject(i))
                    if (parsed != null) {
                        list.add(parsed)
                    }
                }
                list
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ==========================================
    // CRUD CATÁLOGO DE EXERCÍCIOS (EXCLUSIVO ADMIN)
    // ==========================================

    suspend fun createExercise(
        title: String,
        category: String,
        objetivo: String,
        instructions: String,
        videoUrl: String?,
        repeticaoSugerida: String,
        duracaoSegundos: Int,
        token: String?
    ): Exercise? = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("titulo", title.trim())
                put("regiaoCorpo", category.trim())
                put("objetivo", objetivo.trim())
                put("descricaoPassoAPasso", instructions.trim())
                if (!videoUrl.isNullOrBlank()) {
                    put("videoUrl", videoUrl.trim())
                }
                put("repeticaoSugerida", repeticaoSugerida.trim().ifBlank { "10 a 12 repetições" })
                put("duracaoSegundos", if (duracaoSegundos > 0) duracaoSegundos else 30)
            }
            val response = executeRequest(exerciciosBaseUrl, "POST", json.toString(), token = token, timeoutMs = 6000)
            if (response.code in 200..299) {
                parseExercise(JSONObject(response.body))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateExercise(
        numericId: Int,
        title: String,
        category: String,
        objetivo: String,
        instructions: String,
        videoUrl: String?,
        repeticaoSugerida: String,
        duracaoSegundos: Int,
        token: String?
    ): Exercise? = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("titulo", title.trim())
                put("regiaoCorpo", category.trim())
                put("objetivo", objetivo.trim())
                put("descricaoPassoAPasso", instructions.trim())
                put("videoUrl", videoUrl?.trim() ?: "")
                put("repeticaoSugerida", repeticaoSugerida.trim().ifBlank { "10 a 12 repetições" })
                put("duracaoSegundos", if (duracaoSegundos > 0) duracaoSegundos else 30)
                put("ativo", true)
            }
            val response = executeRequest("$exerciciosBaseUrl/$numericId", "PUT", json.toString(), token = token, timeoutMs = 6000)
            if (response.code in 200..299) {
                parseExercise(JSONObject(response.body))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteExercise(
        numericId: Int,
        token: String?
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = executeRequest("$exerciciosBaseUrl/$numericId", "DELETE", null, token = token, timeoutMs = 6000)
            response.code in 200..299
        } catch (e: Exception) {
            false
        }
    }

    private fun parsePlaylist(obj: JSONObject, fallbackUserId: Int): ExercisePlaylist {
        val id = obj.optInt("id", obj.optInt("Id", 0))
        val userId = obj.optInt("usuarioId", obj.optInt("UsuarioId", fallbackUserId))
        val nome = obj.optString("nomeLista", obj.optString("NomeLista", "Minha Playlist"))
        val cat = obj.optString("categoria", obj.optString("Categoria", "")).ifBlank { null }
        val createdAt = obj.optString("createdAt", obj.optString("CreatedAt", ""))

        val exIds = mutableListOf<Int>()
        val exerciciosArr = obj.optJSONArray("exercicios") ?: obj.optJSONArray("Exercicios")
        if (exerciciosArr != null) {
            for (i in 0 until exerciciosArr.length()) {
                val exObj = exerciciosArr.getJSONObject(i)
                val exId = exObj.optInt(
                    "id",
                    exObj.optInt("Id", exObj.optInt("exercicioId", exObj.optInt("ExercicioId", 0)))
                )
                if (exId > 0) {
                    exIds.add(exId)
                }
            }
        }

        return ExercisePlaylist(
            id = id,
            usuarioId = userId,
            name = nome,
            category = cat,
            createdAt = createdAt,
            exerciseNumericIds = exIds
        )
    }

    private fun parseExercise(obj: JSONObject): Exercise? {
        val numericId = obj.optInt("id", obj.optInt("Id", 0))
        val title = obj.optString("titulo", obj.optString("Titulo", obj.optString("title", obj.optString("Title", ""))))
        val regiaoCorpo = obj.optString("regiaoCorpo", obj.optString("RegiaoCorpo", obj.optString("categoria", obj.optString("Categoria", "Coluna"))))
        val objetivo = obj.optString("objetivo", obj.optString("Objetivo", "alongamento"))
        val descricaoPassoAPasso = obj.optString(
            "descricaoPassoAPasso",
            obj.optString("DescricaoPassoAPasso", obj.optString("instrucoes", obj.optString("Instrucoes", "")))
        )
        val imagemIlustracaoUrl = obj.optString("imagemIlustracaoUrl", obj.optString("ImagemIlustracaoUrl", ""))
        val rawVideoUrl = obj.optString("videoUrl", obj.optString("VideoUrl", obj.optString("urlVideo", "")))
        val videoUrl = rawVideoUrl.ifBlank { null }
        val repeticaoSugerida = obj.optString("repeticaoSugerida", obj.optString("RepeticaoSugerida", "10 a 12 repetições"))
        val duracaoSegundos = obj.optInt("duracaoSegundos", obj.optInt("DuracaoSegundos", 30))
        val ativo = obj.optBoolean("ativo", obj.optBoolean("Ativo", true))
        val isSaved = obj.optBoolean("isSaved", obj.optBoolean("IsSaved", false))

        if (!ativo || numericId <= 0 || title.isBlank()) return null

        val tutorialTitle = if (objetivo.isNotBlank() && regiaoCorpo.isNotBlank()) {
            "${objetivo.uppercase()} DE ${regiaoCorpo.uppercase()}"
        } else {
            title.uppercase()
        }

        return Exercise(
            id = "${regiaoCorpo.lowercase()}_$numericId",
            numericId = numericId,
            title = title,
            category = regiaoCorpo,
            videoUrl = videoUrl,
            imagemIlustracaoUrl = imagemIlustracaoUrl.ifBlank { null },
            isSaved = isSaved,
            tutorialTitle = tutorialTitle,
            instructions = descricaoPassoAPasso,
            objetivo = objetivo,
            repeticaoSugerida = repeticaoSugerida,
            duracaoSegundos = duracaoSegundos
        )
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun executeRequest(
        endpointUrl: String,
        method: String,
        jsonString: String?,
        token: String? = null,
        timeoutMs: Int = 4000
    ): HttpResponse {
        val url = URL(endpointUrl)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        conn.setRequestProperty("Accept", "application/json")
        if (!token.isNullOrBlank()) {
            conn.setRequestProperty("Authorization", "Bearer $token")
        }
        conn.connectTimeout = timeoutMs
        conn.readTimeout = timeoutMs

        if (jsonString != null && (method == "POST" || method == "PUT")) {
            conn.doOutput = true
            OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                writer.write(jsonString)
                writer.flush()
            }
        }

        val responseCode = conn.responseCode
        val stream = if (responseCode in 200..299) conn.inputStream else conn.errorStream

        val responseBody = if (stream != null) {
            BufferedReader(InputStreamReader(stream, "UTF-8")).use { it.readText() }
        } else {
            ""
        }

        conn.disconnect()
        return HttpResponse(responseCode, responseBody)
    }
}
