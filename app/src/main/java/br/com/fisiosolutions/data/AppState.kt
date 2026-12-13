package br.com.fisiosolutions.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.com.fisiosolutions.R
import br.com.fisiosolutions.domain.model.Exercise
import br.com.fisiosolutions.domain.model.ExercisePlaylist
import br.com.fisiosolutions.domain.model.UserProfile

data class ErgonomicsTip(
    val id: String,
    val numericId: Int = 0,
    val title: String,
    val category: String = "Escritório",
    val imageResId: Int = R.drawable.ergonomia_escritorio,
    val content: String,
    val imageUrl: String? = null
) {
    fun getImageResId(context: Context): Int {
        return getErgonomicsTipDrawableRes(context, imageUrl, category, imageResId)
    }
}

fun getErgonomicsTipDrawableRes(
    context: Context,
    imageRef: String?,
    category: String? = null,
    fallbackResId: Int = 0
): Int {
    val cleanRef = imageRef?.trim()?.lowercase()
        ?.removeSuffix(".jpeg")
        ?.removeSuffix(".jpg")
        ?.removeSuffix(".png")
        ?.removeSuffix(".xml")
        ?: ""

    if (cleanRef.isNotBlank()) {
        val identifierResId = context.resources.getIdentifier(cleanRef, "drawable", context.packageName)
        if (identifierResId != 0) {
            return identifierResId
        }

        val mappedRes = when (cleanRef) {
            "ergonomia_escritorio" -> R.drawable.ergonomia_escritorio
            "ergonomia_trabalho_pesado" -> R.drawable.ergonomia_trabalho_pesado
            "ergonomics_banner" -> R.drawable.ergonomics_banner
            "exercise_ilustration_1" -> R.drawable.exercise_ilustration_1
            "exercise_ilustration_2" -> R.drawable.exercise_ilustration_2
            "exercise_ilustration_3" -> R.drawable.exercise_ilustration_3
            "exercise_ilustration_4" -> R.drawable.exercise_ilustration_4
            "exercise_ilustration_5" -> R.drawable.exercise_ilustration_5
            else -> 0
        }
        if (mappedRes != 0) {
            return mappedRes
        }
    }

    if (fallbackResId != 0) {
        return fallbackResId
    }

    return if (category?.contains("pesado", ignoreCase = true) == true) {
        R.drawable.ergonomia_trabalho_pesado
    } else {
        R.drawable.ergonomia_escritorio
    }
}

object AppState {
    var currentUser by mutableStateOf<UserProfile?>(null)
    var currentSelectedCategory by mutableStateOf("Coluna")
    var currentSelectedErgonomicsCategory by mutableStateOf("Escritório")
    var selectedHomePlaylistId by mutableStateOf<Int?>(null)

    val categories = listOf("Coluna", "Pescoço", "Braços", "Pernas")
    val ergonomicsCategories = listOf("Escritório", "Trabalho Pesado")
    val exerciseObjectives = listOf("alongamento", "força")

    // Lista reativa de playlists do usuário logado (0 ou muitas)
    val userPlaylists = mutableStateListOf<ExercisePlaylist>()

    // Catálogo reativo observável em todo o Compose
    val allExercises = mutableStateListOf(
        // Categoria: Coluna
        Exercise(
            id = "coluna_1",
            numericId = 1,
            title = "Cat-Cow (Gato e Vaca)",
            category = "Coluna",
            imagemIlustracaoUrl = "coluna_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=fRmgchMhvzU",
            isSaved = false,
            tutorialTitle = "MOBILIDADE E ALÍVIO ESPINHAL",
            instructions = "Apoie os joelhos e mãos no chão em quatro apoios. Ao inspirar, afunde a coluna suavemente em direção ao chão e eleve a cabeça (posição da vaca). Ao expirar, curve a coluna para cima em direção ao teto, recolhendo o pescoço (posição do gato). Repita suavemente de 10 a 12 vezes.",
            objetivo = "alongamento",
            repeticaoSugerida = "10 a 12 repetições",
            duracaoSegundos = 30
        ),
        Exercise(
            id = "coluna_2",
            numericId = 2,
            title = "Ponte Pélvica (Glute Bridge)",
            category = "Coluna",
            imagemIlustracaoUrl = "coluna_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=Z-dSAVAkC-8",
            isSaved = false,
            tutorialTitle = "FORTALECIMENTO LOMBAR E GLÚTEOS",
            instructions = "Deite-se de costas com os joelhos dobrados e pés firmes no chão. Contraia o abdômen e eleve o quadril até formar uma linha reta dos ombros aos joelhos. Mantenha a posição por 3 a 5 segundos e retorne devagar. Faça 3 séries de 10 repetições.",
            objetivo = "força",
            repeticaoSugerida = "3 séries de 10 repetições",
            duracaoSegundos = 45
        ),
        Exercise(
            id = "coluna_3",
            numericId = 3,
            title = "Abraço de Joelhos no Peito",
            category = "Coluna",
            imagemIlustracaoUrl = "coluna_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=M9O6WcN2NX4",
            isSaved = false,
            tutorialTitle = "DESCOMPRESSÃO E ALÍVIO LOMBAR",
            instructions = "Deite-se de costas em uma superfície confortável. Dobre os dois joelhos e traga-os em direção ao peito, abraçando as pernas com as mãos. Mantenha a lombar bem apoiada e faça respirações profundas por 30 segundos.",
            objetivo = "alongamento",
            repeticaoSugerida = "1 série de 30 segundos",
            duracaoSegundos = 30
        ),
        Exercise(
            id = "coluna_4",
            numericId = 4,
            title = "Exercício do Super-Homem",
            category = "Coluna",
            imagemIlustracaoUrl = "coluna_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=rQzF5dMTvaA",
            isSaved = false,
            tutorialTitle = "FORTALECIMENTO DA MUSCULATURA DORSAL",
            instructions = "Deite-se de barriga para baixo com os braços estendidos à frente. Eleve o peito, os braços e as pernas a poucos centímetros do chão, mantendo o pescoço neutro. Mantenha por 3 segundos e retorne. Faça 3 séries de 8 repetições.",
            objetivo = "força",
            repeticaoSugerida = "3 séries de 8 repetições",
            duracaoSegundos = 40
        ),
        Exercise(
            id = "coluna_5",
            numericId = 5,
            title = "Rotação de Tronco Deitado",
            category = "Coluna",
            imagemIlustracaoUrl = "coluna_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=Q1FKHldSEgQ",
            isSaved = false,
            tutorialTitle = "MOBILIDADE TORÁCICA E LOMBAR",
            instructions = "Deite-se de costas com os braços abertos em T. Dobre os joelhos e deixe-os cair suavemente para o lado direito, enquanto olha para o lado esquerdo. Mantenha por 20 a 30 segundos e inverta o lado.",
            objetivo = "alongamento",
            repeticaoSugerida = "20 a 30 segundos de cada lado",
            duracaoSegundos = 60
        ),

        // Categoria: Pescoço
        Exercise(
            id = "pescoco_6",
            numericId = 6,
            title = "Inclinação Lateral do Pescoço",
            category = "Pescoço",
            imagemIlustracaoUrl = "pescoco_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=mx0qN_HrURs",
            isSaved = false,
            tutorialTitle = "ALONGAMENTO DO TRAPÉZIO SUPERIOR",
            instructions = "Sentado ereto, incline a cabeça trazendo a orelha direita em direção ao ombro direito. Use a mão direita para aplicar uma leve e suave pressão sobre a cabeça. Mantenha por 25 segundos e repita no lado esquerdo.",
            objetivo = "alongamento",
            repeticaoSugerida = "25 segundos cada lado",
            duracaoSegundos = 50
        ),
        Exercise(
            id = "pescoco_7",
            numericId = 7,
            title = "Retração Cervical (Queixo Duplo)",
            category = "Pescoço",
            imagemIlustracaoUrl = "pescoco_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=-44s2eafc2A",
            isSaved = false,
            tutorialTitle = "CORREÇÃO DE POSTURA CERVICAL",
            instructions = "Sentado com as costas retas, deslize a cabeça horizontalmente para trás (como se quisesse fazer um queixo duplo), mantendo o olhar para a frente. Segure por 3 segundos e relaxe. Realize 10 repetições.",
            objetivo = "força",
            repeticaoSugerida = "10 repetições",
            duracaoSegundos = 30
        ),
        Exercise(
            id = "pescoco_8",
            numericId = 8,
            title = "Rotação Cervical Suave",
            category = "Pescoço",
            imagemIlustracaoUrl = "pescoco_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=17M6hkRzSX0",
            isSaved = false,
            tutorialTitle = "MOBILIDADE DAS VÉRTEBRAS CERVICAIS",
            instructions = "Mantenha os ombros relaxados e gire a cabeça devagar olhando por cima do ombro direito até sentir um alongamento leve. Mantenha por 15 segundos e gire para o esquerdo. Repita 3 vezes de cada lado.",
            objetivo = "alongamento",
            repeticaoSugerida = "3 vezes de cada lado",
            duracaoSegundos = 30
        ),
        Exercise(
            id = "pescoco_9",
            numericId = 9,
            title = "Alongamento Flexor Anterior",
            category = "Pescoço",
            imagemIlustracaoUrl = "pescoco_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=P0MgHeTxirI",
            isSaved = false,
            tutorialTitle = "ALÍVIO DE TENSÃO ANTERIOR",
            instructions = "Sentado com a postura ereta, incline suavemente a cabeça para trás, elevando o queixo em direção ao teto. Abra e feche a boca devagar para intensificar o alongamento na parte frontal do pescoço. Mantenha por 20 segundos.",
            objetivo = "alongamento",
            repeticaoSugerida = "20 segundos",
            duracaoSegundos = 20
        ),

        // Categoria: Braços
        Exercise(
            id = "bracos_10",
            numericId = 10,
            title = "Alongamento de Flexores do Punho",
            category = "Braços",
            imagemIlustracaoUrl = "bracos_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=wJMA-8f0adk",
            isSaved = false,
            tutorialTitle = "PREVENÇÃO DE LER/DORT NO PUNHO",
            instructions = "Estenda o braço direito à frente com a palma voltada para cima. Com a mão esquerda, puxe os dedos para baixo e para trás em direção ao corpo, mantendo o cotovelo esticado. Mantenha por 25 segundos de cada lado.",
            objetivo = "alongamento",
            repeticaoSugerida = "25 segundos cada lado",
            duracaoSegundos = 50
        ),
        Exercise(
            id = "bracos_11",
            numericId = 11,
            title = "Alongamento de Tríceps sobre a Cabeça",
            category = "Braços",
            imagemIlustracaoUrl = "bracos_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=Z3bCInsMCMQ",
            isSaved = false,
            tutorialTitle = "ALONGAMENTO DE TRÍCEPS E OMBROS",
            instructions = "Eleve o braço direito, dobre o cotovelo e leve a mão atrás das costas. Com a mão esquerda, segure o cotovelo direito e puxe-o suavemente para trás. Mantenha a posição por 20 segundos em cada braço.",
            objetivo = "alongamento",
            repeticaoSugerida = "20 segundos cada lado",
            duracaoSegundos = 40
        ),
        Exercise(
            id = "bracos_12",
            numericId = 12,
            title = "Alongamento Cruzado de Ombro",
            category = "Braços",
            imagemIlustracaoUrl = "bracos_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=pw4Noz6PAmM",
            isSaved = false,
            tutorialTitle = "ALÍVIO DE TENSÃO NOS OMBROS",
            instructions = "Traga o braço direito estendido horizontalmente sobre o peito. Com o braço esquerdo, pressione-o suavemente contra o corpo até sentir o alongamento no ombro e tríceps. Mantenha por 20 segundos de cada lado.",
            objetivo = "alongamento",
            repeticaoSugerida = "20 segundos cada lado",
            duracaoSegundos = 40
        ),
        Exercise(
            id = "bracos_13",
            numericId = 13,
            title = "Rotação de Punhos e Antebraço",
            category = "Braços",
            imagemIlustracaoUrl = "bracos_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=cRdD6T----Y",
            isSaved = false,
            tutorialTitle = "MOBILIDADE ARTICULAR PARA DIGITADORES",
            instructions = "Feche as mãos levemente em punho e faça movimentos circulares lentos 10 vezes no sentido horário e 10 vezes no sentido anti-horário. Abra e feche a palma das mãos energicamente 15 vezes.",
            objetivo = "alongamento",
            repeticaoSugerida = "10 rotações cada sentido",
            duracaoSegundos = 30
        ),

        // Categoria: Pernas
        Exercise(
            id = "pernas_14",
            numericId = 14,
            title = "Alongamento de Isquiotibiais",
            category = "Pernas",
            imagemIlustracaoUrl = "pernas_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=es0jTRpXcPg",
            isSaved = false,
            tutorialTitle = "ALONGAMENTO DA CADEIA POSTERIOR",
            instructions = "Sentado na ponta de uma cadeira, estenda uma perna à frente apoiando o calcanhar no chão. Mantenha a coluna ereta e incline o tronco suavemente para a frente a partir do quadril. Mantenha por 30 segundos em cada perna.",
            objetivo = "alongamento",
            repeticaoSugerida = "30 segundos cada perna",
            duracaoSegundos = 60
        ),
        Exercise(
            id = "pernas_15",
            numericId = 15,
            title = "Alongamento de Panturrilha na Parede",
            category = "Pernas",
            imagemIlustracaoUrl = "pernas_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=kc2glDjeNfQ",
            isSaved = false,
            tutorialTitle = "ALONGAMENTO DE PANTURRILHA",
            instructions = "Apoie as mãos em uma parede e dê um passo para trás com a perna direita, mantendo o calcanhar no chão e o joelho esticado. Dobre o joelho esquerdo para a frente até sentir a panturrilha direita. Mantenha 30 segundos de cada lado.",
            objetivo = "alongamento",
            repeticaoSugerida = "30 segundos cada lado",
            duracaoSegundos = 60
        ),
        Exercise(
            id = "pernas_16",
            numericId = 16,
            title = "Alongamento de Quadríceps em Pé",
            category = "Pernas",
            imagemIlustracaoUrl = "pernas_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=cnmKbSCB0F0",
            isSaved = false,
            tutorialTitle = "ALONGAMENTO DA PARTE ANTERIOR DA COXA",
            instructions = "Em pé, apoie uma mão na parede para equilíbrio. Dobre o joelho direito trazendo o calcanhar ao glúteo e segure o tornozelo com a mão direita. Mantenha os joelhos alinhados e o corpo ereto por 25 segundos. Inverta o lado.",
            objetivo = "alongamento",
            repeticaoSugerida = "25 segundos cada perna",
            duracaoSegundos = 50
        ),
        Exercise(
            id = "pernas_17",
            numericId = 17,
            title = "Elevação de Calcanhares",
            category = "Pernas",
            imagemIlustracaoUrl = "pernas_placeholder",
            videoUrl = "https://www.youtube.com/watch?v=AWm6Hc7nw3g",
            isSaved = false,
            tutorialTitle = "FORTALECIMENTO E CIRCULAÇÃO DAS PERNAS",
            instructions = "Em pé com os pés afastados na largura do quadril, eleve-se sobre a ponta dos pés contraindo a panturrilha no topo. Desça suavemente até encostar o calcanhar no chão. Realize 3 séries de 12 repetições.",
            objetivo = "força",
            repeticaoSugerida = "3 séries de 12 repetições",
            duracaoSegundos = 45
        )
    )

    val allErgonomicsTips = mutableStateListOf(
        ErgonomicsTip(
            id = "tip_1",
            numericId = 1,
            title = "Altura Correta do Monitor e Distância dos Olhos",
            category = "Escritório",
            imageResId = R.drawable.ergonomia_escritorio,
            content = "Posicionar o monitor adequadamente previne dores no pescoço e fadiga visual durante longas jornadas de trabalho.\n\nPrincipais orientações:\n1. Mantenha o topo da tela na altura dos seus olhos ou ligeiramente abaixo.\n2. A distância entre a tela e seus olhos deve ser equivalente ao comprimento do seu braço (aproximadamente 50 a 70 cm).\n3. Incline levemente a tela para trás (10 a 20 graus) para evitar reflexos da iluminação ambiente.",
            imageUrl = "ergonomia_escritorio.jpeg"
        ),
        ErgonomicsTip(
            id = "tip_2",
            numericId = 2,
            title = "Ajuste da Cadeira e Postura Sentada",
            category = "Escritório",
            imageResId = R.drawable.ergonomia_escritorio,
            content = "Uma cadeira bem regulada distribui o peso do corpo de forma uniforme e reduz a pressão sobre a coluna vertebral.\n\nComo ajustar sua cadeira:\n1. Ajuste a altura do assento para que os joelhos fiquem dobrados em um ângulo de 90 graus e ambos os pés fiquem totalmente apoiados no chão.\n2. Utilize o suporte lombar da cadeira para manter a curva natural da parte inferior das costas.\n3. Ajuste os apoios de braço para que os cotovelos fiquem em 90 graus e os ombros permaneçam relaxados.",
            imageUrl = "ergonomia_escritorio.jpeg"
        ),
        ErgonomicsTip(
            id = "tip_3",
            numericId = 3,
            title = "Posicionamento do Teclado e Mouse (Prevenção LER/DORT)",
            category = "Escritório",
            imageResId = R.drawable.ergonomia_escritorio,
            content = "LER (Lesão por Esforço Repetitivo) e DORT (Distúrbios Osteomusculares Relacionados ao Trabalho) são frequentes em quem digita por muitas horas.\n\nRecomendações fundamentais:\n1. Mantenha o teclado e o mouse no mesmo nível e próximos ao corpo.\n2. Evite dobrar os punhos para cima ou para os lados durante a digitação; os punhos devem permanecer neutros e retos.\n3. Utilize descansos de punho macios e mouses ergonômicos ou verticais se sentir desconforto frequente.",
            imageUrl = "ergonomia_escritorio.jpeg"
        ),
        ErgonomicsTip(
            id = "tip_4",
            numericId = 4,
            title = "A Regra 20-20-20 para Alívio do Cansaço Visual",
            category = "Escritório",
            imageResId = R.drawable.ergonomia_escritorio,
            content = "Olhar para telas por longos períodos reduz a frequência de piscadas, gerando ressecamento nos olhos e dores de cabeça.\n\nComo praticar a regra 20-20-20:\n1. A cada 20 minutos de trabalho em frente à tela...\n2. Olhe para um objeto ou ponto situado a pelo menos 6 metros (20 pés) de distância.\n3. Mantenha o foco nesse ponto distante por 20 segundos.\nIsso permite que os músculos oculares relaxem completamente.",
            imageUrl = "ergonomia_escritorio.jpeg"
        ),
        ErgonomicsTip(
            id = "tip_5",
            numericId = 5,
            title = "Pausas Ativas e Microintervalos Durante a Jornada",
            category = "Escritório",
            imageResId = R.drawable.ergonomia_escritorio,
            content = "Permanecer na mesma posição por mais de 1 hora consecutiva reduz a circulação sanguínea e aumenta a rigidez muscular.\n\nHábitos saudáveis diários:\n1. Faça micropausas de 2 a 3 minutos a cada hora para se levantar, caminhar um pouco e beber água.\n2. Realize alongamentos leves de pescoço, ombros e punhos durante as pausas.\n3. Alterne entre trabalhar sentado e em pé caso possua uma mesa com regulagem de altura.",
            imageUrl = "ergonomia_escritorio.jpeg"
        ),
        ErgonomicsTip(
            id = "tip_6",
            numericId = 6,
            title = "Técnica Correta para Levantamento de Cargas e Pesos",
            category = "Trabalho Pesado",
            imageResId = R.drawable.ergonomia_trabalho_pesado,
            content = "Levantar volumes e caixas pesadas sem a técnica adequada causa lesões graves nos discos lombares.\n\nRegras de segurança:\n1. Posicione os pés separados na largura dos ombros e aproxime-se o máximo possível da carga.\n2. Flexione os joelhos e mantenha a coluna reta ao descer para pegar o objeto.\n3. Use a força das pernas para subir e nunca gire o tronco enquanto sustenta o peso.",
            imageUrl = "ergonomia_trabalho_pesado.jpeg"
        ),
        ErgonomicsTip(
            id = "tip_7",
            numericId = 7,
            title = "Postura e Calçados para Trabalho Prolongado em Pé",
            category = "Trabalho Pesado",
            imageResId = R.drawable.ergonomia_trabalho_pesado,
            content = "Permanecer em pé por longos turnos em superfícies rígidas gera sobrecarga nas articulações dos joelhos, calcanhares e lombar.\n\nRecomendações:\n1. Utilize calçados de segurança com palmilhas ergonômicas e amortecimento de impacto.\n2. Distribua o peso do corpo igualmente entre os dois pés e evite travar os joelhos em hiperextensão.\n3. Sempre que possível, utilize um apoio elevado para alternar o descanso de um dos pés.",
            imageUrl = "ergonomia_trabalho_pesado.jpeg"
        ),
        ErgonomicsTip(
            id = "tip_8",
            numericId = 8,
            title = "Pausas para Descompressão e Prevenção de Fadiga Extrema",
            category = "Trabalho Pesado",
            imageResId = R.drawable.ergonomia_trabalho_pesado,
            content = "O esforço físico intenso sem pausas adequadas leva à fadiga muscular e aumenta significativamente o risco de acidentes.\n\nHábitos preventivos:\n1. Faça pausas estratégicas de 5 minutos a cada hora de esforço contínuo em ambiente ventilado.\n2. Mantenha hidratação constante ao longo do turno para prevenir cãibras.\n3. Realize mobilidade de ombros e rotações suaves de tronco nos intervalos.",
            imageUrl = "ergonomia_trabalho_pesado.jpeg"
        )
    )

    fun clearUserState() {
        currentUser = null
        userPlaylists.clear()
        selectedHomePlaylistId = null
        syncSavedFlagsFromPlaylists()
    }

    fun getExerciseById(id: String): Exercise? {
        return allExercises.find { it.id == id || it.numericId.toString() == id || it.id.endsWith("_$id") }
    }

    fun getExerciseByNumericId(numericId: Int): Exercise? {
        return allExercises.find { it.numericId == numericId }
    }

    fun getErgonomicsTipById(id: String): ErgonomicsTip? {
        return allErgonomicsTips.find { it.id == id || it.numericId.toString() == id }
    }

    // ==========================================
    // CRUD CATÁLOGO DE DICAS DE ERGONOMIA (ADMIN)
    // ==========================================

    fun setErgonomicsTips(tips: List<ErgonomicsTip>) {
        allErgonomicsTips.clear()
        allErgonomicsTips.addAll(tips)
    }

    fun addOrUpdateErgonomicsTip(tip: ErgonomicsTip) {
        val idx = allErgonomicsTips.indexOfFirst {
            (tip.numericId > 0 && it.numericId == tip.numericId) || it.id == tip.id
        }
        if (idx >= 0) {
            allErgonomicsTips[idx] = tip
        } else {
            allErgonomicsTips.add(0, tip)
        }
    }

    fun removeErgonomicsTip(numericId: Int) {
        allErgonomicsTips.removeAll { it.numericId == numericId || it.id == "tip_$numericId" }
    }

    // ==========================================
    // CRUD CATÁLOGO DE EXERCÍCIOS (ADMIN)
    // ==========================================

    fun addOrUpdateExercise(exercise: Exercise) {
        val savedIds = getAllSavedNumericIds()
        val idx = allExercises.indexOfFirst {
            (exercise.numericId > 0 && it.numericId == exercise.numericId) || it.id == exercise.id
        }
        val normalized = exercise.copy(isSaved = savedIds.contains(exercise.numericId))
        if (idx >= 0) {
            val prevCompleted = allExercises[idx].isCompletedToday
            allExercises[idx] = normalized.copy(isCompletedToday = prevCompleted)
        } else {
            allExercises.add(0, normalized)
        }
    }

    fun removeExercise(numericId: Int) {
        allExercises.removeAll { it.numericId == numericId }
        for (i in userPlaylists.indices) {
            val pl = userPlaylists[i]
            if (pl.exerciseNumericIds.contains(numericId)) {
                userPlaylists[i] = pl.copy(
                    exerciseNumericIds = pl.exerciseNumericIds.filter { it != numericId }
                )
            }
        }
    }

    // ==========================================
    // PLAYLISTS DE EXERCÍCIOS DO USUÁRIO (0..N)
    // ==========================================

    fun setPlaylists(playlists: List<ExercisePlaylist>) {
        userPlaylists.clear()
        userPlaylists.addAll(playlists)
        ensureValidSelectedHomePlaylist()
        syncSavedFlagsFromPlaylists()
    }

    fun addOrUpdatePlaylist(playlist: ExercisePlaylist) {
        val idx = userPlaylists.indexOfFirst { it.id == playlist.id }
        if (idx >= 0) {
            userPlaylists[idx] = playlist
        } else {
            userPlaylists.add(playlist)
        }
        ensureValidSelectedHomePlaylist()
        syncSavedFlagsFromPlaylists()
    }

    fun removePlaylist(playlistId: Int) {
        userPlaylists.removeAll { it.id == playlistId }
        ensureValidSelectedHomePlaylist()
        syncSavedFlagsFromPlaylists()
    }

    fun getPlaylistById(playlistId: Int): ExercisePlaylist? {
        return userPlaylists.find { it.id == playlistId }
    }

    fun getExercisesForPlaylist(playlistId: Int): List<Exercise> {
        val playlist = getPlaylistById(playlistId) ?: return emptyList()
        return playlist.exerciseNumericIds.mapNotNull { numId ->
            allExercises.find { it.numericId == numId }
        }
    }

    fun isExerciseInPlaylist(playlistId: Int, numericId: Int): Boolean {
        return getPlaylistById(playlistId)?.exerciseNumericIds?.contains(numericId) == true
    }

    fun getPlaylistsContainingExercise(numericId: Int): List<ExercisePlaylist> {
        return userPlaylists.filter { it.exerciseNumericIds.contains(numericId) }
    }

    fun addExerciseToPlaylistState(playlistId: Int, numericId: Int) {
        val idx = userPlaylists.indexOfFirst { it.id == playlistId }
        if (idx >= 0) {
            val current = userPlaylists[idx]
            if (!current.exerciseNumericIds.contains(numericId)) {
                userPlaylists[idx] = current.copy(
                    exerciseNumericIds = current.exerciseNumericIds + numericId
                )
                syncSavedFlagsFromPlaylists()
            }
        }
    }

    fun removeExerciseFromPlaylistState(playlistId: Int, numericId: Int) {
        val idx = userPlaylists.indexOfFirst { it.id == playlistId }
        if (idx >= 0) {
            val current = userPlaylists[idx]
            userPlaylists[idx] = current.copy(
                exerciseNumericIds = current.exerciseNumericIds.filter { it != numericId }
            )
            syncSavedFlagsFromPlaylists()
        }
    }

    private fun ensureValidSelectedHomePlaylist() {
        val currentId = selectedHomePlaylistId
        if (userPlaylists.isEmpty()) {
            selectedHomePlaylistId = null
        } else if (currentId == null || userPlaylists.none { it.id == currentId }) {
            selectedHomePlaylistId = userPlaylists.first().id
        }
    }

    private fun getAllSavedNumericIds(): Set<Int> {
        return userPlaylists.flatMap { it.exerciseNumericIds }.toSet()
    }

    private fun syncSavedFlagsFromPlaylists() {
        val savedNumericIds = getAllSavedNumericIds()
        syncSavedExercises(savedNumericIds)
    }

    // ==========================================
    // MÉTODOS REATIVOS DE EXERCÍCIOS
    // ==========================================

    fun getSavedExercises(): List<Exercise> {
        return allExercises.filter { it.isSaved }
    }

    fun getSavedExercisesForCategory(category: String): List<Exercise> {
        return allExercises.filter { it.isSaved && it.category == category }
    }

    fun toggleCompletedToday(exerciseId: String) {
        val index = allExercises.indexOfFirst { it.id == exerciseId }
        if (index != -1) {
            allExercises[index] = allExercises[index].copy(
                isCompletedToday = !allExercises[index].isCompletedToday
            )
        }
    }

    fun syncSavedExercises(savedNumericIds: Set<Int>) {
        for (i in allExercises.indices) {
            val shouldBeSaved = savedNumericIds.contains(allExercises[i].numericId)
            if (allExercises[i].isSaved != shouldBeSaved) {
                allExercises[i] = allExercises[i].copy(isSaved = shouldBeSaved)
            }
        }
    }

    fun updateExercisesFromApi(apiExercises: List<Exercise>) {
        if (apiExercises.isEmpty()) return
        val playlistSavedIds = getAllSavedNumericIds()
        val completedIds = allExercises.filter { it.isCompletedToday }.map { it.numericId }.toSet()

        allExercises.clear()
        allExercises.addAll(
            apiExercises.map { ex ->
                ex.copy(
                    isSaved = if (userPlaylists.isNotEmpty()) {
                        playlistSavedIds.contains(ex.numericId)
                    } else {
                        ex.isSaved
                    },
                    isCompletedToday = completedIds.contains(ex.numericId)
                )
            }
        )
    }
}
