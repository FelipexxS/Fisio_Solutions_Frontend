package br.com.fisiosolutions.domain.model

import br.com.fisiosolutions.R

data class Exercise(
    val id: String,
    val numericId: Int = 0,
    val title: String,
    val category: String,
    val imageResId: Int = R.drawable.coluna_placeholder_horizontal,
    val imagemIlustracaoUrl: String? = null,
    val videoUrl: String? = null,
    val isSaved: Boolean = false,
    val isCompletedToday: Boolean = false,
    val tutorialTitle: String = "ALONGAMENTO DE QUADRIL E LOMBAR",
    val instructions: String = "Para alongar, deitar de barriga para cima e dobrar os joelhos mantendo os pés no chão, ou deixando uma perna esticada. Com a ajuda das mãos, trazer um joelho em direção ao peito, mantendo essa posição por cerca de 15 segundos. Fazer o mesmo com a outra perna, repetindo o movimento por 2 vezes em cada perna.\n\nLembre-se de fazer os movimentos de forma controlada, respeitando seus limites e evitando dor intensa, e se a dor persistir, consulte um médico.",
    val objetivo: String = "alongamento",
    val repeticaoSugerida: String = "10 a 12 repetições",
    val duracaoSegundos: Int = 30
) {
    fun getImageResId(isVertical: Boolean = false): Int {
        return getExerciseDrawableRes(
            imageRef = imagemIlustracaoUrl,
            category = category,
            isVertical = isVertical
        )
    }
}

fun getExerciseDrawableRes(
    imageRef: String? = null,
    category: String? = null,
    isVertical: Boolean = false
): Int {
    val cleanRef = imageRef?.lowercase()?.trim() ?: ""
    val cleanCategory = category?.lowercase()?.trim() ?: ""

    val baseKey = when {
        cleanRef.contains("coluna") || cleanCategory.contains("coluna") -> "coluna_placeholder"
        cleanRef.contains("pesco") || cleanCategory.contains("pesco") -> "pescoco_placeholder"
        cleanRef.contains("braco") || cleanRef.contains("braço") || cleanCategory.contains("braco") || cleanCategory.contains("braço") -> "bracos_placeholder"
        cleanRef.contains("perna") || cleanCategory.contains("perna") -> "pernas_placeholder"
        else -> "coluna_placeholder"
    }

    val suffix = if (isVertical) "_vertical" else "_horizontal"
    val resourceName = baseKey + suffix

    return when (resourceName) {
        "coluna_placeholder_vertical" -> R.drawable.coluna_placeholder_vertical
        "coluna_placeholder_horizontal" -> R.drawable.coluna_placeholder_horizontal
        "pescoco_placeholder_vertical" -> R.drawable.pescoco_placeholder_vertical
        "pescoco_placeholder_horizontal" -> R.drawable.pescoco_placeholder_horizontal
        "bracos_placeholder_vertical" -> R.drawable.bracos_placeholder_vertical
        "bracos_placeholder_horizontal" -> R.drawable.bracos_placeholder_horizontal
        "pernas_placeholder_vertical" -> R.drawable.pernas_placeholder_vertical
        "pernas_placeholder_horizontal" -> R.drawable.pernas_placeholder_horizontal
        else -> if (isVertical) R.drawable.coluna_placeholder_vertical else R.drawable.coluna_placeholder_horizontal
    }
}

