package br.com.fisiosolutions.data.repository

import android.content.Context
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.data.local.AuthDbHelper
import br.com.fisiosolutions.data.local.SessionManager
import br.com.fisiosolutions.data.remote.ListasApiClient
import br.com.fisiosolutions.data.remote.RecommendedExerciseDto
import br.com.fisiosolutions.domain.model.Exercise
import br.com.fisiosolutions.domain.model.ExercisePlaylist
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Normalizer

class ExerciseRepository(private val context: Context) {

    private val dbHelper = AuthDbHelper.getInstance(context)
    private val sessionManager = SessionManager.getInstance(context)
    private val apiClient = ListasApiClient()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    companion object {
        @Volatile
        private var instance: ExerciseRepository? = null

        fun getInstance(context: Context): ExerciseRepository {
            return instance ?: synchronized(this) {
                instance ?: ExerciseRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    fun syncSavedExercises() {
        syncCatalogAndPlaylists()
    }

    /**
     * Sincroniza o catálogo de exercícios e todas as playlists (0..N) do usuário atual.
     */
    fun syncCatalogAndPlaylists() {
        val user = AppState.currentUser ?: sessionManager.getCurrentUser()
        val userId = user?.id ?: 0
        val token = sessionManager.getToken()

        // 1. Carrega catálogo e playlists do SQLite local imediatamente
        val localExercises = dbHelper.getAllExercicios()
        if (localExercises.isNotEmpty()) {
            AppState.updateExercisesFromApi(localExercises)
        } else {
            dbHelper.saveAllExercicios(AppState.allExercises.toList())
        }

        if (userId > 0 && user?.isAdmin != true) {
            val localPlaylists = dbHelper.getUserPlaylists(userId)
            AppState.setPlaylists(localPlaylists)
        } else {
            AppState.setPlaylists(emptyList())
        }

        // 2. Sincroniza com a API C# .NET em background
        repositoryScope.launch {
            val remoteExercises = apiClient.getAllExercises(userId.takeIf { it > 0 }, token)
            if (remoteExercises.isNotEmpty()) {
                dbHelper.saveAllExercicios(remoteExercises)
                withContext(Dispatchers.Main) {
                    AppState.updateExercisesFromApi(remoteExercises)
                }
            }

            if (userId > 0 && user?.isAdmin != true) {
                val remotePlaylists = apiClient.getPlaylists(userId, token)
                if (remotePlaylists != null) {
                    dbHelper.replaceUserPlaylists(userId, remotePlaylists)
                    withContext(Dispatchers.Main) {
                        AppState.setPlaylists(remotePlaylists)
                    }
                }
            }
        }
    }

    // ==========================================
    // CRUD DE PLAYLISTS DO CLIENTE (0..N)
    // ==========================================

    fun createPlaylist(
        name: String,
        initialExerciseId: String? = null,
        onResult: (ExercisePlaylist?) -> Unit = {}
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) {
            onResult(null)
            return
        }

        val user = AppState.currentUser ?: sessionManager.getCurrentUser()
        val userId = user?.id ?: 1
        val token = sessionManager.getToken()
        val initialNumericId = initialExerciseId?.let { id ->
            AppState.getExerciseById(id)?.numericId
        }?.takeIf { it > 0 }

        repositoryScope.launch {
            val remoteCreated = apiClient.createPlaylist(
                nomeLista = trimmedName,
                usuarioId = userId,
                exercicioInicialId = initialNumericId,
                token = token
            )

            val finalPlaylist = if (remoteCreated != null) {
                dbHelper.createPlaylist(
                    userId = userId,
                    name = remoteCreated.name,
                    category = remoteCreated.category,
                    initialExerciseIds = remoteCreated.exerciseNumericIds,
                    forcedId = remoteCreated.id
                )
                remoteCreated
            } else {
                dbHelper.createPlaylist(
                    userId = userId,
                    name = trimmedName,
                    initialExerciseIds = listOfNotNull(initialNumericId)
                )
            }

            withContext(Dispatchers.Main) {
                AppState.addOrUpdatePlaylist(finalPlaylist)
                onResult(finalPlaylist)
            }
        }
    }

    fun renamePlaylist(
        playlistId: Int,
        newName: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val trimmed = newName.trim()
        if (trimmed.isBlank()) {
            onComplete(false)
            return
        }

        val user = AppState.currentUser ?: sessionManager.getCurrentUser()
        val userId = user?.id ?: 1
        val token = sessionManager.getToken()

        val existing = AppState.getPlaylistById(playlistId)
        if (existing != null) {
            AppState.addOrUpdatePlaylist(existing.copy(name = trimmed))
        }
        dbHelper.updatePlaylistName(playlistId, trimmed)

        repositoryScope.launch {
            apiClient.updatePlaylist(playlistId, trimmed, userId, token)
            withContext(Dispatchers.Main) {
                onComplete(true)
            }
        }
    }

    fun deletePlaylist(
        playlistId: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val user = AppState.currentUser ?: sessionManager.getCurrentUser()
        val userId = user?.id ?: 1
        val token = sessionManager.getToken()

        AppState.removePlaylist(playlistId)
        dbHelper.deletePlaylist(playlistId)

        repositoryScope.launch {
            apiClient.deletePlaylist(playlistId, userId, token)
            withContext(Dispatchers.Main) {
                onComplete(true)
            }
        }
    }

    fun addExerciseToPlaylist(
        playlistId: Int,
        exerciseId: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val user = AppState.currentUser ?: sessionManager.getCurrentUser()
        val userId = user?.id ?: 1
        val token = sessionManager.getToken()
        val exercise = AppState.getExerciseById(exerciseId) ?: run {
            onComplete(false)
            return
        }
        val numericId = exercise.numericId

        AppState.addExerciseToPlaylistState(playlistId, numericId)
        dbHelper.addExerciseToPlaylist(playlistId, numericId)

        repositoryScope.launch {
            apiClient.addExerciseToPlaylist(playlistId, numericId, userId, token)
            withContext(Dispatchers.Main) {
                onComplete(true)
            }
        }
    }

    fun removeExerciseFromPlaylist(
        playlistId: Int,
        exerciseId: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val user = AppState.currentUser ?: sessionManager.getCurrentUser()
        val userId = user?.id ?: 1
        val token = sessionManager.getToken()
        val exercise = AppState.getExerciseById(exerciseId) ?: run {
            onComplete(false)
            return
        }
        val numericId = exercise.numericId

        AppState.removeExerciseFromPlaylistState(playlistId, numericId)
        dbHelper.removeExerciseFromPlaylist(playlistId, numericId)

        repositoryScope.launch {
            apiClient.removeExerciseFromPlaylist(playlistId, numericId, userId, token)
            withContext(Dispatchers.Main) {
                onComplete(true)
            }
        }
    }

    /**
     * Fallback offline para gerar a playlist inicial "Playlist para [Profissão]" caso o cadastro
     * ocorra sem conexão com a API C# .NET.
     */
    fun createOfflineInitialPlaylistForProfession(userId: Int, profession: String): ExercisePlaylist {
        val cleanProf = profession.trim().ifBlank { "Paciente" }
        val recommendedIds = recommendInitialIdsByProfessionLocally(cleanProf)
        val created = dbHelper.createPlaylist(
            userId = userId,
            name = "Playlist para $cleanProf",
            initialExerciseIds = recommendedIds
        )
        AppState.setPlaylists(listOf(created))
        return created
    }

    // ==========================================
    // CRUD DE EXERCÍCIOS DO CATÁLOGO (ADMIN)
    // ==========================================

    fun createExercise(
        title: String,
        category: String,
        objetivo: String,
        instructions: String,
        videoUrl: String?,
        repeticaoSugerida: String,
        duracaoSegundos: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val token = sessionManager.getToken()
        repositoryScope.launch {
            val remote = apiClient.createExercise(
                title = title,
                category = category,
                objetivo = objetivo,
                instructions = instructions,
                videoUrl = videoUrl,
                repeticaoSugerida = repeticaoSugerida,
                duracaoSegundos = duracaoSegundos,
                token = token
            )

            val finalExercise = if (remote != null) {
                remote
            } else {
                val nextId = (AppState.allExercises.maxOfOrNull { it.numericId } ?: 17) + 1
                val cleanCat = category.trim().ifBlank { "Coluna" }
                val cleanObj = objetivo.trim().ifBlank { "alongamento" }
                Exercise(
                    id = "${cleanCat.lowercase()}_$nextId",
                    numericId = nextId,
                    title = title.trim(),
                    category = cleanCat,
                    videoUrl = videoUrl?.trim()?.ifBlank { null },
                    tutorialTitle = "${cleanObj.uppercase()} DE ${cleanCat.uppercase()}",
                    instructions = instructions.trim(),
                    objetivo = cleanObj,
                    repeticaoSugerida = repeticaoSugerida.trim().ifBlank { "10 a 12 repetições" },
                    duracaoSegundos = if (duracaoSegundos > 0) duracaoSegundos else 30
                )
            }

            dbHelper.insertOrUpdateExercicio(finalExercise)
            withContext(Dispatchers.Main) {
                AppState.addOrUpdateExercise(finalExercise)
                onComplete(true)
            }
        }
    }

    fun updateExercise(
        numericId: Int,
        title: String,
        category: String,
        objetivo: String,
        instructions: String,
        videoUrl: String?,
        repeticaoSugerida: String,
        duracaoSegundos: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val token = sessionManager.getToken()
        repositoryScope.launch {
            val remote = apiClient.updateExercise(
                numericId = numericId,
                title = title,
                category = category,
                objetivo = objetivo,
                instructions = instructions,
                videoUrl = videoUrl,
                repeticaoSugerida = repeticaoSugerida,
                duracaoSegundos = duracaoSegundos,
                token = token
            )

            val cleanCat = category.trim().ifBlank { "Coluna" }
            val cleanObj = objetivo.trim().ifBlank { "alongamento" }
            val finalExercise = remote ?: Exercise(
                id = "${cleanCat.lowercase()}_$numericId",
                numericId = numericId,
                title = title.trim(),
                category = cleanCat,
                videoUrl = videoUrl?.trim()?.ifBlank { null },
                tutorialTitle = "${cleanObj.uppercase()} DE ${cleanCat.uppercase()}",
                instructions = instructions.trim(),
                objetivo = cleanObj,
                repeticaoSugerida = repeticaoSugerida.trim().ifBlank { "10 a 12 repetições" },
                duracaoSegundos = if (duracaoSegundos > 0) duracaoSegundos else 30
            )

            dbHelper.insertOrUpdateExercicio(finalExercise)
            withContext(Dispatchers.Main) {
                AppState.addOrUpdateExercise(finalExercise)
                onComplete(true)
            }
        }
    }

    fun deleteExercise(
        numericId: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val token = sessionManager.getToken()
        repositoryScope.launch {
            apiClient.deleteExercise(numericId, token)
            dbHelper.deleteExercicio(numericId)
            withContext(Dispatchers.Main) {
                AppState.removeExercise(numericId)
                onComplete(true)
            }
        }
    }

    fun toggleCompletedToday(exerciseId: String) {
        AppState.toggleCompletedToday(exerciseId)
    }

    suspend fun recommendExercisesByComplaint(queixa: String): List<RecommendedExerciseDto> {
        val user = sessionManager.getCurrentUser()
        val userId = user?.id ?: 1
        val token = sessionManager.getToken()

        val remoteResult = apiClient.recommendExercisesByComplaint(queixa, userId, token)
        if (remoteResult.isNotEmpty()) {
            return remoteResult
        }

        return recommendLocallyFallback(queixa)
    }

    private fun recommendInitialIdsByProfessionLocally(profession: String): List<Int> {
        val norm = removeAccents(profession.lowercase())
        val heavyTerms = listOf(
            "pedreiro", "construcao", "mecanico", "eletricista", "estoquista",
            "logistica", "entregador", "operador", "industria", "limpeza",
            "enferm", "cuidador", "garcom", "cozinheir", "motorista", "caminhoneiro"
        )
        val isHeavyOrStanding = heavyTerms.any { norm.contains(it) }
        val priorityRegions = if (isHeavyOrStanding) {
            listOf("Coluna", "Pernas", "Braços", "Pescoço")
        } else {
            listOf("Pescoço", "Braços", "Coluna", "Pernas")
        }

        val selected = mutableListOf<Int>()
        for (region in priorityRegions) {
            val match = AppState.allExercises.firstOrNull {
                it.category.equals(region, ignoreCase = true) && !selected.contains(it.numericId)
            }
            if (match != null) {
                selected.add(match.numericId)
            }
        }
        return selected
    }

    private fun recommendLocallyFallback(queixa: String): List<RecommendedExerciseDto> {
        val normalizedQueixa = removeAccents(queixa.lowercase())

        val regionSynonyms = mapOf(
            "Coluna" to listOf(
                "coluna", "costas", "lombar", "postura", "sentado", "cadeira",
                "quadril", "ciatico", "hernia", "tronco", "abdominal", "pelvica", "curvado"
            ),
            "Pescoço" to listOf(
                "pescoco", "cervical", "cabeca", "torcicolo", "nuca", "queixo",
                "monitor", "tela", "olhar", "tensao", "estresse", "enxaqueca", "trapezio"
            ),
            "Braços" to listOf(
                "braco", "bracos", "punho", "mao", "maos", "dedo", "dedos", "digitar",
                "digitacao", "teclado", "mouse", "tendinite", "ler", "dort", "formigamento",
                "ombro", "ombros", "cotovelo", "antebraco", "triceps", "carpo"
            ),
            "Pernas" to listOf(
                "perna", "pernas", "joelho", "joelhos", "panturrilha", "calcanhar",
                "pe", "pes", "coxa", "quadriceps", "isquiotibiais", "caminhar",
                "em pe", "corrida", "tornozelo", "caibra", "circulacao"
            )
        )

        val scored = mutableListOf<Pair<RecommendedExerciseDto, Int>>()
        val words = normalizedQueixa
            .split(" ", ",", ".", ";", "-", "/", "?", "!")
            .filter { it.length >= 3 }

        for (ex in AppState.allExercises) {
            var score = 0
            val catNorm = removeAccents(ex.category.lowercase())
            val titleNorm = removeAccents(ex.title.lowercase())
            val instNorm = removeAccents(ex.instructions.lowercase())

            regionSynonyms[ex.category]?.forEach { term ->
                if (normalizedQueixa.contains(term)) {
                    score += 5
                }
            }

            for (word in words) {
                if (titleNorm.contains(word)) score += 6
                if (instNorm.contains(word)) score += 3
                if (catNorm.contains(word)) score += 5
            }

            if (score > 0) {
                scored.add(
                    RecommendedExerciseDto(
                        numericId = ex.numericId,
                        motivoRecomendacao = "Recomendado para ${ex.category.lowercase()}: auxilia no alívio e mobilidade relacionados à sua queixa."
                    ) to score
                )
            }
        }

        if (scored.isEmpty()) {
            return AppState.allExercises.take(3).map {
                RecommendedExerciseDto(
                    numericId = it.numericId,
                    motivoRecomendacao = "Exercício global recomendado para ${it.category.lowercase()}."
                )
            }
        }

        return scored
            .sortedByDescending { it.second }
            .take(4)
            .map { it.first }
    }

    private fun removeAccents(input: String): String {
        val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
        return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
