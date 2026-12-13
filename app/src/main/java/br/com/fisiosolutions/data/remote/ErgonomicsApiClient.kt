package br.com.fisiosolutions.data.remote

import br.com.fisiosolutions.R
import br.com.fisiosolutions.data.ErgonomicsTip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class ErgonomicsApiClient(
    private var baseUrl: String = "http://10.0.2.2:5002/api/dicas-ergonomia"
) {

    fun setBaseUrl(url: String) {
        this.baseUrl = url.trimEnd('/')
    }

    suspend fun getTips(categoria: String? = null): List<ErgonomicsTip> = withContext(Dispatchers.IO) {
        try {
            val url = if (!categoria.isNullOrBlank()) {
                "$baseUrl?categoria=${java.net.URLEncoder.encode(categoria.trim(), "UTF-8")}"
            } else {
                baseUrl
            }
            val response = executeRequest(url, "GET", null)
            if (response.code in 200..299) {
                val array = JSONArray(response.body)
                val list = mutableListOf<ErgonomicsTip>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(parseTip(obj))
                }
                list
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getTipById(id: Int): ErgonomicsTip? = withContext(Dispatchers.IO) {
        try {
            val response = executeRequest("$baseUrl/$id", "GET", null)
            if (response.code in 200..299) {
                parseTip(JSONObject(response.body))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createTip(
        title: String,
        content: String,
        category: String = "Escritório",
        imageUrl: String? = null,
        token: String? = null
    ): ErgonomicsTip? = withContext(Dispatchers.IO) {
        try {
            val defaultImg = if (category.equals("Trabalho Pesado", ignoreCase = true)) {
                "ergonomia_trabalho_pesado.jpeg"
            } else {
                "ergonomia_escritorio.jpeg"
            }
            val finalImgUrl = imageUrl?.ifBlank { null } ?: defaultImg
            val json = JSONObject().apply {
                put("titulo", title.trim())
                put("categoria", category.trim())
                put("conteudo", content.trim())
                put("imagemIlustracaoUrl", finalImgUrl)
            }
            val response = executeRequest(baseUrl, "POST", json.toString(), token = token)
            if (response.code in 200..299) {
                parseTip(JSONObject(response.body))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateTip(
        id: Int,
        title: String,
        content: String,
        category: String = "Escritório",
        imageUrl: String? = null,
        token: String? = null
    ): ErgonomicsTip? = withContext(Dispatchers.IO) {
        try {
            val defaultImg = if (category.equals("Trabalho Pesado", ignoreCase = true)) {
                "ergonomia_trabalho_pesado.jpeg"
            } else {
                "ergonomia_escritorio.jpeg"
            }
            val finalImgUrl = imageUrl?.ifBlank { null } ?: defaultImg
            val json = JSONObject().apply {
                put("titulo", title.trim())
                put("categoria", category.trim())
                put("conteudo", content.trim())
                put("imagemIlustracaoUrl", finalImgUrl)
                put("ativo", true)
            }
            val response = executeRequest("$baseUrl/$id", "PUT", json.toString(), token = token)
            if (response.code in 200..299) {
                parseTip(JSONObject(response.body))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteTip(
        id: Int,
        token: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = executeRequest("$baseUrl/$id", "DELETE", null, token = token)
            response.code in 200..299
        } catch (e: Exception) {
            false
        }
    }

    suspend fun generatePersonalizedTipByIa(
        usuarioId: Int?,
        profissao: String?,
        categoria: String? = null,
        token: String? = null
    ): ErgonomicsTip? = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                if (usuarioId != null && usuarioId > 0) {
                    put("usuarioId", usuarioId)
                }
                if (!profissao.isNullOrBlank()) {
                    put("profissao", profissao.trim())
                }
                if (!categoria.isNullOrBlank()) {
                    put("categoria", categoria.trim())
                }
            }
            val response = executeRequest("$baseUrl/gerar-ia", "POST", json.toString(), token = token, timeoutMs = 10000)
            if (response.code in 200..299) {
                parseTip(JSONObject(response.body))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun parseTip(obj: JSONObject): ErgonomicsTip {
        val id = obj.optInt("id", obj.optInt("Id", 0))
        val titulo = obj.optString("titulo", obj.optString("Titulo", ""))
        val categoria = obj.optString("categoria", obj.optString("Categoria", "Escritório"))
        val conteudo = obj.optString("conteudo", obj.optString("Conteudo", ""))
        val defaultImg = if (categoria.equals("Trabalho Pesado", ignoreCase = true)) {
            "ergonomia_trabalho_pesado.jpeg"
        } else {
            "ergonomia_escritorio.jpeg"
        }
        val rawImgUrl = obj.optString("imagemIlustracaoUrl", obj.optString("ImagemIlustracaoUrl", defaultImg)).ifBlank { defaultImg }

        val defaultResId = if (categoria.equals("Trabalho Pesado", ignoreCase = true)) {
            R.drawable.ergonomia_trabalho_pesado
        } else {
            R.drawable.ergonomia_escritorio
        }

        return ErgonomicsTip(
            id = "tip_$id",
            numericId = id,
            title = titulo,
            category = categoria,
            imageResId = defaultResId,
            content = conteudo,
            imageUrl = rawImgUrl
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
            OutputStreamWriter(conn.outputStream, "UTF-8").use { os ->
                os.write(jsonString)
                os.flush()
            }
        }

        val code = conn.responseCode
        val inputStream = if (code in 200..299) conn.inputStream else conn.errorStream
        val responseBody = inputStream?.let { stream ->
            BufferedReader(InputStreamReader(stream, "UTF-8")).use { reader ->
                reader.readText()
            }
        } ?: ""

        conn.disconnect()
        return HttpResponse(code, responseBody)
    }
}
