package br.com.fisiosolutions.presentation.exercisedetail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.fisiosolutions.R
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.presentation.components.BreadcrumbItem
import br.com.fisiosolutions.presentation.components.ExpandableHeader
import br.com.fisiosolutions.presentation.components.FisioBreadcrumb
import br.com.fisiosolutions.presentation.components.FisioHomeButton
import br.com.fisiosolutions.presentation.theme.AccentGreen
import br.com.fisiosolutions.presentation.theme.FisioSolutionsTheme
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView as NativeYouTubePlayerView
import kotlinx.coroutines.delay
import java.util.Locale

// Ícone do Temporizador customizado para garantir compilação nativa
private val TimerIcon: ImageVector
    get() = ImageVector.Builder(
        name = "Timer",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color(0xFF006A60)), pathFillType = PathFillType.NonZero) {
            moveTo(15f, 1f)
            lineTo(9f, 1f)
            lineTo(9f, 3f)
            lineTo(15f, 3f)
            lineTo(15f, 1f)
            close()
            moveTo(12f, 6f)
            curveTo(7.03f, 6f, 3f, 10.03f, 3f, 15f)
            curveTo(3f, 19.97f, 7.03f, 24f, 12f, 24f)
            curveTo(16.97f, 24f, 21f, 19.97f, 21f, 15f)
            curveTo(21f, 10.03f, 16.97f, 6f, 12f, 6f)
            close()
            moveTo(12f, 22f)
            curveTo(8.13f, 22f, 5f, 18.87f, 5f, 15f)
            curveTo(5f, 11.13f, 8.13f, 8f, 12f, 8f)
            curveTo(15.87f, 8f, 19f, 11.13f, 19f, 15f)
            curveTo(19f, 18.87f, 15.87f, 22f, 12f, 22f)
            close()
            moveTo(13f, 10f)
            lineTo(11f, 10f)
            lineTo(11f, 16f)
            lineTo(16f, 16f)
            lineTo(16f, 14f)
            lineTo(13f, 14f)
            lineTo(13f, 10f)
            close()
        }
    }.build()

// Ícone de Pausa customizado
private val PauseIcon: ImageVector
    get() = ImageVector.Builder(
        name = "Pause",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White), pathFillType = PathFillType.NonZero) {
            moveTo(6f, 19f)
            lineTo(10f, 19f)
            lineTo(10f, 5f)
            lineTo(6f, 5f)
            lineTo(6f, 19f)
            close()
            moveTo(14f, 5f)
            lineTo(14f, 19f)
            lineTo(18f, 19f)
            lineTo(18f, 5f)
            lineTo(14f, 5f)
            close()
        }
    }.build()

/**
 * Função utilitária para extrair o ID de 11 caracteres do YouTube a partir de diversos formatos de URL.
 */
fun extractYouTubeVideoId(url: String?): String? {
    if (url.isNullOrBlank()) return null
    val cleanUrl = url.trim()

    if (cleanUrl.length == 11 && !cleanUrl.contains("/") && !cleanUrl.contains("?") && !cleanUrl.contains(":")) {
        return cleanUrl
    }

    val pattern = "(?:youtube\\.com/(?:[^/]+/.+|(?:v|e(?:mbed)?)/|.*[?&]v=)|youtu\\.be/)([^\"&?#/\\s]{11})"
    val regex = Regex(pattern, RegexOption.IGNORE_CASE)
    val matchResult = regex.find(cleanUrl)
    return matchResult?.groupValues?.get(1)
}

@Composable
fun ExerciseDetailScreen(
    exerciseId: String = "coluna_1",
    exerciseTitle: String = "Alongamento da coluna",
    categoryName: String = "Coluna",
    tutorialTitle: String = "ALONGAMENTO DE QUADRIL E LOMBAR",
    imageResId: Int = R.drawable.coluna_placeholder_horizontal,
    instructions: String = "Para alongar a lombar, deitar de barriga para cima e dobrar os joelhos mantendo os pés no chão, ou deixando uma perna esticada. Com a ajuda das mãos, trazer um joelho em direção ao peito, mantendo essa posição por cerca de 15 segundos. Fazer o mesmo com a outra perna, repetindo o movimento por 2 vezes em cada perna.\n\nLembre-se de fazer os movimentos de forma controlada, respeitando seus limites e evitando dor intensa, e se a dor persistir, consulte um médico.",
    videoUrl: String? = "https://www.youtube.com/watch?v=kqnua4rHVVA",
    duracaoSegundos: Int = 30,
    repeticaoSugerida: String = "10 a 12 repetições",
    userName: String = AppState.currentUser?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
    userProfession: String = AppState.currentUser?.profession?.ifBlank { "Paciente" } ?: "Paciente",
    isDarkTheme: Boolean = false,
    initialIsSaved: Boolean = false,
    initialIsCompleted: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExerciseList: () -> Unit = {},
    onNavigateToMyList: () -> Unit = {},
    onNavigateToEditAccount: () -> Unit = {},
    onSwitchUser: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isSaved by remember { mutableStateOf(initialIsSaved) }
    var isCompletedToday by remember { mutableStateOf(initialIsCompleted) }

    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    val youtubeVideoId = remember(videoUrl) { extractYouTubeVideoId(videoUrl) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 72.dp) // Espaço para a barra flutuante inferior
        ) {
            // Expandable Header Component
            ExpandableHeader(
                userName = userName,
                userProfession = userProfession,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateToMyList = onNavigateToMyList,
                onNavigateToEditAccount = onNavigateToEditAccount,
                onSwitchUser = onSwitchUser
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Linha de Navegação Superior: Botão Home & Breadcrumb Interativo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FisioHomeButton(onClick = onNavigateToHome)

                    Spacer(modifier = Modifier.width(16.dp))

                    val breadcrumbItems = remember(categoryName, exerciseTitle, onNavigateToExerciseList) {
                        listOf(
                            BreadcrumbItem(
                                title = categoryName,
                                onClick = onNavigateToExerciseList
                            ),
                            BreadcrumbItem(
                                title = exerciseTitle,
                                onClick = null
                            )
                        )
                    }

                    FisioBreadcrumb(
                        items = breadcrumbItems,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Checkbox de Conclusão Diária com Semântica de Estado e Alvo Mínimo de 48dp
                val completionDescription = if (isCompletedToday) "Exercício marcado como concluído hoje" else "Exercício não marcado como concluído hoje"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Checkbox) {
                            isCompletedToday = !isCompletedToday
                        }
                        .semantics(mergeDescendants = true) {
                            contentDescription = completionDescription
                            stateDescription = if (isCompletedToday) "Concluído hoje" else "Não concluído"
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Checkbox(
                        checked = isCompletedToday,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Exercício Concluído Hoje",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Card de Demonstração (Player do YouTube NATIVO ou Ilustração Estática)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) Color(0xFF2C2C2C) else Color(0xFFFFF9E6)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tutorialTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!youtubeVideoId.isNullOrBlank()) {
                            // Player de Vídeo Nativo Acessível da Biblioteca android-youtube-player
                            YouTubePlayerView(
                                videoId = youtubeVideoId,
                                title = exerciseTitle,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            // Fallback para Ilustração Técnica
                            Image(
                                painter = painterResource(id = imageResId),
                                contentDescription = "Ilustração técnica demonstrando a postura do exercício $exerciseTitle",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Componente Acessível de Temporizador / Cronômetro de Execução
                ExerciseTimerCard(
                    duracaoSegundos = duracaoSegundos,
                    repeticaoSugerida = repeticaoSugerida
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card de Instruções e Orientações ("Como Fazer?")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, Color(0xFFFFC75F).copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Como Fazer?",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = instructions,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 22.sp,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Start
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Bottom Sticky Layer com Área de Toque 48dp e Feedback Tátil/Semântico
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isSaved) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isSaved = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .semantics {
                            contentDescription = "Remover $exerciseTitle da minha lista"
                            stateDescription = "Salvo na minha lista"
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC8E6C9),
                        contentColor = Color(0xFF1B5E20)
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Salvo na minha lista",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AccentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isSaved = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .semantics {
                            contentDescription = "Adicionar $exerciseTitle à minha lista"
                            stateDescription = "Não salvo"
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Adicionar a Lista",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

/**
 * Componente do Player de Vídeo Nativo do YouTube utilizando android-youtube-player.
 * Resolve os erros de origem/CORS e restrições de WebView (Erro 152-4), além de oferecer
 * botão direto para abrir o vídeo no aplicativo do YouTube.
 */
@Composable
fun YouTubePlayerView(
    videoId: String,
    title: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    NativeYouTubePlayerView(ctx).apply {
                        lifecycleOwner.lifecycle.addObserver(this)
                        addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                            override fun onReady(youTubePlayer: YouTubePlayer) {
                                youTubePlayer.cueVideo(videoId, 0f)
                            }
                        })
                    }
                },
                update = { view ->
                    // Atualização dinâmica caso o vídeo mude
                },
                onRelease = { view ->
                    view.release()
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Botão de Fallback Acessível para abrir o vídeo diretamente no aplicativo do YouTube
        OutlinedButton(
            onClick = {
                try {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/watch?v=$videoId")
                    )
                    context.startActivity(intent)
                } catch (_: Exception) {
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .semantics {
                    contentDescription = "Abrir o vídeo $title diretamente no aplicativo do YouTube"
                },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Text(
                text = "Assistir no App do YouTube ↗",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            )
        }
    }
}

/**
 * Card do Temporizador de Execução com controles acessíveis (Início, Pausa, Reinício) e anúncio falado para TalkBack.
 */
@Composable
fun ExerciseTimerCard(
    duracaoSegundos: Int,
    repeticaoSugerida: String,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val totalSeconds = remember(duracaoSegundos) { if (duracaoSegundos > 0) duracaoSegundos else 30 }

    var timeLeft by remember(totalSeconds) { mutableIntStateOf(totalSeconds) }
    var isRunning by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }

    // Efeito de contagem regressiva a cada 1 segundo
    LaunchedEffect(isRunning, timeLeft) {
        if (isRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft--
        } else if (isRunning && timeLeft == 0) {
            isRunning = false
            isFinished = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val progress = if (totalSeconds > 0) timeLeft.toFloat() / totalSeconds.toFloat() else 0f
    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    // Descrição acessível para TalkBack/Leitores de Tela
    val timerStatusDesc = when {
        isFinished -> "Temporizador finalizado! Exercício concluído."
        isRunning -> "Temporizador em execução. $timeLeft segundos restantes."
        else -> "Temporizador pausado em $timeLeft segundos."
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cabeçalho do Cronômetro
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = TimerIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Temporizador de Execução",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sugestão de Repetições / Meta
            Text(
                text = "Meta sugerida: $repeticaoSugerida ($totalSeconds seg)",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Display do Tempo Restante com Semântica de Região Viva (LiveRegion) para TalkBack
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = timerStatusDesc
                    }
            ) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 42.sp,
                        letterSpacing = 2.sp
                    ),
                    color = if (isFinished) AccentGreen else MaterialTheme.colorScheme.primary
                )

                if (isFinished) {
                    Text(
                        text = "Parabéns! Exercício Finalizado!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Barra de Progresso Acessível
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isFinished) AccentGreen else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Botões de Controle (Iniciar / Pausar & Reiniciar) com área de toque mínima de 48dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botão de Iniciar / Pausar
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isFinished) {
                            timeLeft = totalSeconds
                            isFinished = false
                            isRunning = true
                        } else {
                            isRunning = !isRunning
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .weight(1f)
                        .semantics {
                            contentDescription = if (isRunning) "Pausar temporizador" else "Iniciar temporizador"
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) Color(0xFFE53935) else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isRunning) PauseIcon else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) "Pausar" else if (isFinished) "Reiniciar" else "Iniciar",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Botão de Reset
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isRunning = false
                        isFinished = false
                        timeLeft = totalSeconds
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .weight(0.8f)
                        .semantics {
                            contentDescription = "Reiniciar tempo para $totalSeconds segundos"
                        },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Zerar",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExerciseDetailScreenLightPreview() {
    FisioSolutionsTheme(darkTheme = false) {
        ExerciseDetailScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun ExerciseDetailScreenDarkPreview() {
    FisioSolutionsTheme(darkTheme = true) {
        ExerciseDetailScreen(isDarkTheme = true)
    }
}
