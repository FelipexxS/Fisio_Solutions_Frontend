package br.com.fisiosolutions.domain.model

data class ExercisePlaylist(
    val id: Int,
    val usuarioId: Int,
    val name: String,
    val category: String? = null,
    val createdAt: String = "",
    val exerciseNumericIds: List<Int> = emptyList()
)

