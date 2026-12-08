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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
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
import br.com.fisiosolutions.data.repository.ExerciseRepository
import br.com.fisiosolutions.presentation.components.BreadcrumbItem
import br.com.fisiosolutions.presentation.components.ExerciseFormDialog
import br.com.fisiosolutions.presentation.components.ExpandableHeader
import br.com.fisiosolutions.presentation.components.FisioBreadcrumb
import br.com.fisiosolutions.presentation.components.FisioHomeButton
import br.com.fisiosolutions.presentation.components.SelectPlaylistDialog
import br.com.fisiosolutions.presentation.theme.AccentGreen
import br.com.fisiosolutions.presentation.theme.FisioSolutionsTheme
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView as NativeYouTubePlayerView
import kotlinx.coroutines.delay
import java.util.Locale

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
    instructions: String = "Para alongar a lombar, deitar de barriga para cima e dobrar os joelhos mantendo os pés no chão.",
    videoUrl: String? = "https://www.youtube.com/watch?v=kqnua4rHVVA",
    duracaoSegundos: Int = 30,
    repeticaoSugerida: String = "10 a 12 repetições",
    userName: String = AppState.currentUser?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
    userProfession: String = AppState.currentUser?.profession?.ifBlank { "Paciente" } ?: "Paciente",
    isAdmin: Boolean = AppState.currentUser?.isAdmin == true,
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
    val context = LocalContext.current
    val exerciseRepository = remember { ExerciseRepository.getInstance(context) }

    val liveExercise = AppState.getExerciseById(exerciseId)
    val currentTitle = liveExercise?.title ?: exerciseTitle
    val currentCategory = liveExercise?.category ?: categoryName
    val currentTutorialTitle = liveExercise?.tutorialTitle ?: tutorialTitle
    val currentInstructions = liveExercise?.instructions ?: instructions
    val currentVideoUrl = if (liveExercise != null) liveExercise.videoUrl else videoUrl
    val currentDuracao = liveExercise?.duracaoSegundos ?: duracaoSegundos
    val currentRepeticao = liveExercise?.repeticaoSugerida ?: repeticaoSugerida
    val currentImageRes = liveExercise?.getImageResId(isVertical = false) ?: imageResId

    val isCompletedToday = liveExercise?.isCompletedToday ?: initialIsCompleted
    val savedPlaylistsCount = if (liveExercise != null) {
        AppState.getPlaylistsContainingExercise(liveExercise.numericId).size
    } else if (initialIsSaved) 1 else 0

    var showPlaylistDialog by remember { mutableStateOf(false) }
    var showEditExerciseDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    val youtubeVideoId = remember(currentVideoUrl) { extractYouTubeVideoId(currentVideoUrl) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 72.dp)
        ) {
            ExpandableHeader(
                userName = userName,
                userProfession = userProfession,
                isAdmin = isAdmin,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FisioHomeButton(onClick = onNavigateToHome)

                    Spacer(modifier = Modifier.width(16.dp))

                    val breadcrumbItems = remember(currentCategory, currentTitle, onNavigateToExerciseList) {
                        listOf(
                            BreadcrumbItem(
                                title = currentCategory,
                                onClick = onNavigateToExerciseList
                            ),
                            BreadcrumbItem(
                                title = currentTitle,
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

                if (!isAdmin) {
                    val completionDescription = if (isCompletedToday) {
                        "Exercício marcado como concluído hoje"
                    } else {
                        "Exercício não marcado como concluído hoje"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Checkbox) {
                                if (liveExercise != null) {
                                    exerciseRepository.toggleCompletedToday(liveExercise.id)
                                }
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
                }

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
                            text = currentTutorialTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!youtubeVideoId.isNullOrBlank()) {
                            YouTubePlayerView(
                                videoId = youtubeVideoId,
                                title = currentTitle,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = currentImageRes),
                                contentDescription = "Ilustração técnica demonstrando a postura do exercício $currentTitle",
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

                ExerciseTimerCard(
                    duracaoSegundos = currentDuracao,
                    repeticaoSugerida = currentRepeticao
                )

                Spacer(modifier = Modifier.height(16.dp))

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
                            text = currentInstructions,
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

        // Barra Inferior Flutuante (Admin: Editar / Excluir | Cliente: Salvar em Playlist)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showEditExerciseDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics {
                                contentDescription = "Editar exercício $currentTitle. Botão."
                            }
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Editar", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showDeleteConfirmDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE53935),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics {
                                contentDescription = "Excluir exercício $currentTitle. Botão."
                            }
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Excluir", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (savedPlaylistsCount > 0) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showPlaylistDialog = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .semantics {
                            contentDescription = "Gerenciar playlists de $currentTitle. Atualmente salvo em $savedPlaylistsCount playlists."
                            stateDescription = "Salvo em playlist"
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC8E6C9),
                        contentColor = Color(0xFF1B5E20)
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Salvo em $savedPlaylistsCount playlist(s) • Gerenciar",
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
                        showPlaylistDialog = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .semantics {
                            contentDescription = "Escolher playlist para salvar $currentTitle"
                            stateDescription = "Não salvo"
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Salvar em Playlist",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        if (showPlaylistDialog && liveExercise != null && !isAdmin) {
            SelectPlaylistDialog(
                exercise = liveExercise,
                playlists = AppState.userPlaylists,
                onDismiss = { showPlaylistDialog = false },
                onSelectPlaylist = { playlistId ->
                    exerciseRepository.addExerciseToPlaylist(playlistId, liveExercise.id)
                    showPlaylistDialog = false
                },
                onRemoveFromPlaylist = { playlistId ->
                    exerciseRepository.removeExerciseFromPlaylist(playlistId, liveExercise.id)
                },
                onCreatePlaylistAndSave = { playlistName ->
                    exerciseRepository.createPlaylist(
                        name = playlistName,
                        initialExerciseId = liveExercise.id
                    ) {
                        showPlaylistDialog = false
                    }
                }
            )
        }

        if (showEditExerciseDialog && liveExercise != null && isAdmin) {
            ExerciseFormDialog(
                initialExercise = liveExercise,
                defaultCategory = liveExercise.category,
                onDismiss = { showEditExerciseDialog = false },
                onConfirm = { title, category, objetivo, updatedInstructions, updatedVideoUrl, repeticao, duracao ->
                    exerciseRepository.updateExercise(
                        numericId = liveExercise.numericId,
                        title = title,
                        category = category,
                        objetivo = objetivo,
                        instructions = updatedInstructions,
                        videoUrl = updatedVideoUrl,
                        repeticaoSugerida = repeticao,
                        duracaoSegundos = duracao
                    ) {
                        showEditExerciseDialog = false
                    }
                }
            )
        }

        if (showDeleteConfirmDialog && liveExercise != null && isAdmin) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false },
                title = {
                    Text(
                        text = "Excluir Exercício",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Text("Deseja realmente excluir o exercício \"${liveExercise.title}\" do catálogo?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            exerciseRepository.deleteExercise(liveExercise.numericId) {
                                showDeleteConfirmDialog = false
                                onNavigateToExerciseList()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE53935),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Excluir", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showDeleteConfirmDialog = false },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancelar")
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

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
                update = { },
                onRelease = { view ->
                    view.release()
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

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

            Text(
                text = "Meta sugerida: $repeticaoSugerida ($totalSeconds seg)",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
