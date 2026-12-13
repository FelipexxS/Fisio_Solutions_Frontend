package br.com.fisiosolutions.data.repository

import android.content.Context
import br.com.fisiosolutions.R
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.data.ErgonomicsTip
import br.com.fisiosolutions.data.local.AuthDbHelper
import br.com.fisiosolutions.data.local.SessionManager
import br.com.fisiosolutions.data.remote.ErgonomicsApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ErgonomicsRepository(private val context: Context) {

    private val dbHelper = AuthDbHelper.getInstance(context)
    private val sessionManager = SessionManager.getInstance(context)
    private val apiClient = ErgonomicsApiClient()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    companion object {
        @Volatile
        private var instance: ErgonomicsRepository? = null

        fun getInstance(context: Context): ErgonomicsRepository {
            return instance ?: synchronized(this) {
                instance ?: ErgonomicsRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    /**
     * Sincroniza as dicas de ergonomia do SQLite local e da API C# .NET.
     */
    fun syncTips() {
        val localTips = dbHelper.getAllDicas()
        if (localTips.isNotEmpty()) {
            AppState.setErgonomicsTips(localTips)
        } else {
            dbHelper.saveAllDicas(AppState.allErgonomicsTips.toList())
        }

        repositoryScope.launch {
            val remoteTips = apiClient.getTips()
            if (remoteTips.isNotEmpty()) {
                dbHelper.saveAllDicas(remoteTips)
                withContext(Dispatchers.Main) {
                    AppState.setErgonomicsTips(remoteTips)
                }
            }
        }
    }

    /**
     * Gera uma nova dica de ergonomia por IA sob comando do Administrador.
     */
    fun generateTipByIaForAdmin(
        targetProfession: String,
        category: String? = null,
        onComplete: (ErgonomicsTip?) -> Unit = {}
    ) {
        val token = sessionManager.getToken()
        val user = AppState.currentUser ?: sessionManager.getCurrentUser()
        val cleanProf = targetProfession.trim().ifBlank { "Profissional de Escritório" }

        repositoryScope.launch {
            val remoteGenerated = apiClient.generatePersonalizedTipByIa(
                usuarioId = user?.id,
                profissao = cleanProf,
                categoria = category,
                token = token
            )
            val finalTip = if (remoteGenerated != null) {
                dbHelper.insertOrUpdateDica(
                    remoteGenerated.numericId,
                    remoteGenerated.title,
                    remoteGenerated.category,
                    remoteGenerated.content,
                    remoteGenerated.imageUrl ?: "ergonomics_banner"
                )
                remoteGenerated
            } else {
                generateLocalPersonalizedTipFallback(cleanProf, category ?: "Escritório")
            }

            withContext(Dispatchers.Main) {
                AppState.addOrUpdateErgonomicsTip(finalTip)
                onComplete(finalTip)
            }
        }
    }

    private fun generateLocalPersonalizedTipFallback(profession: String, category: String): ErgonomicsTip {
        val currentTips = dbHelper.getAllDicas().ifEmpty { AppState.allErgonomicsTips.toList() }
        val isHeavy = category.equals("Trabalho Pesado", ignoreCase = true)
        val defaultImg = if (isHeavy) "ergonomia_trabalho_pesado.jpeg" else "ergonomia_escritorio.jpeg"
        val defaultRes = if (isHeavy) R.drawable.ergonomia_trabalho_pesado else R.drawable.ergonomia_escritorio

        val title = "Ergonomia Prática para $profession"
        val content = "Na rotina como $profession, ajustes ergonômicos preventivos reduzem a sobrecarga articular e a fadiga ao final do turno.\n\nOrientações práticas:\n1. Mantenha a coluna alinhada e evite posturas estáticas por mais de 50 minutos seguidos.\n2. Posicione ferramentas e objetos frequentes na zona de alcance próximo ao tronco.\n3. Realize pausas curtas de alongamento e hidratação ao longo do expediente."

        val nextId = (currentTips.maxOfOrNull { it.numericId } ?: 10) + 1
        val localTip = ErgonomicsTip(
            id = "tip_$nextId",
            numericId = nextId,
            title = title,
            category = category,
            imageResId = defaultRes,
            content = content,
            imageUrl = defaultImg
        )

        dbHelper.insertOrUpdateDica(nextId, localTip.title, localTip.category, localTip.content, defaultImg)
        return localTip
    }

    /**
     * Cria uma nova dica de ergonomia (Exclusivo Admin - POST /api/dicas-ergonomia).
     */
    fun createTip(
        title: String,
        content: String,
        category: String = "Escritório",
        imageUrl: String? = null,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val token = sessionManager.getToken()
        val defaultImg = if (category.equals("Trabalho Pesado", ignoreCase = true)) {
            "ergonomia_trabalho_pesado.jpeg"
        } else {
            "ergonomia_escritorio.jpeg"
        }
        val finalImgUrl = imageUrl?.ifBlank { null } ?: defaultImg

        repositoryScope.launch {
            val created = apiClient.createTip(title, content, category, finalImgUrl, token = token)
            if (created != null) {
                dbHelper.insertOrUpdateDica(
                    created.numericId,
                    created.title,
                    created.category,
                    created.content,
                    created.imageUrl ?: finalImgUrl
                )
                withContext(Dispatchers.Main) {
                    AppState.addOrUpdateErgonomicsTip(created)
                    onComplete(true)
                }
            } else {
                val tempId = (AppState.allErgonomicsTips.maxOfOrNull { it.numericId } ?: 0) + 1
                val defaultRes = if (category.equals("Trabalho Pesado", ignoreCase = true)) {
                    R.drawable.ergonomia_trabalho_pesado
                } else {
                    R.drawable.ergonomia_escritorio
                }
                val localTip = ErgonomicsTip(
                    id = "tip_$tempId",
                    numericId = tempId,
                    title = title.trim(),
                    category = category,
                    imageResId = defaultRes,
                    content = content.trim(),
                    imageUrl = finalImgUrl
                )
                dbHelper.insertOrUpdateDica(tempId, localTip.title, category, localTip.content, finalImgUrl)
                withContext(Dispatchers.Main) {
                    AppState.addOrUpdateErgonomicsTip(localTip)
                    onComplete(true)
                }
            }
        }
    }

    /**
     * Atualiza uma dica de ergonomia existente (Exclusivo Admin - PUT /api/dicas-ergonomia/{id}).
     */
    fun updateTip(
        numericId: Int,
        title: String,
        content: String,
        category: String = "Escritório",
        imageUrl: String? = null,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val token = sessionManager.getToken()
        val defaultImg = if (category.equals("Trabalho Pesado", ignoreCase = true)) {
            "ergonomia_trabalho_pesado.jpeg"
        } else {
            "ergonomia_escritorio.jpeg"
        }
        val finalImgUrl = imageUrl?.ifBlank { null } ?: defaultImg

        repositoryScope.launch {
            val updated = apiClient.updateTip(numericId, title, content, category, finalImgUrl, token = token)
            val defaultRes = if (category.equals("Trabalho Pesado", ignoreCase = true)) {
                R.drawable.ergonomia_trabalho_pesado
            } else {
                R.drawable.ergonomia_escritorio
            }
            val finalTip = updated ?: ErgonomicsTip(
                id = "tip_$numericId",
                numericId = numericId,
                title = title.trim(),
                category = category,
                imageResId = defaultRes,
                content = content.trim(),
                imageUrl = finalImgUrl
            )

            dbHelper.insertOrUpdateDica(
                finalTip.numericId,
                finalTip.title,
                finalTip.category,
                finalTip.content,
                finalTip.imageUrl ?: finalImgUrl
            )

            withContext(Dispatchers.Main) {
                AppState.addOrUpdateErgonomicsTip(finalTip)
                onComplete(true)
            }
        }
    }

    /**
     * Remove uma dica de ergonomia (Exclusivo Admin - DELETE /api/dicas-ergonomia/{id}).
     */
    fun deleteTip(
        numericId: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val token = sessionManager.getToken()
        repositoryScope.launch {
            apiClient.deleteTip(numericId, token = token)
            dbHelper.deleteDica(numericId)
            withContext(Dispatchers.Main) {
                AppState.removeErgonomicsTip(numericId)
                onComplete(true)
            }
        }
    }
}
