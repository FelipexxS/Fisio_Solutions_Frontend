package br.com.fisiosolutions.presentation.ergonomicsdetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fisiosolutions.R
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.data.getErgonomicsTipDrawableRes
import br.com.fisiosolutions.data.repository.ErgonomicsRepository
import br.com.fisiosolutions.presentation.components.BreadcrumbItem
import br.com.fisiosolutions.presentation.components.ExpandableHeader
import br.com.fisiosolutions.presentation.components.FisioBreadcrumb
import br.com.fisiosolutions.presentation.components.FisioHomeButton
import br.com.fisiosolutions.presentation.ergonomicslist.ErgonomicsTipFormDialog
import br.com.fisiosolutions.presentation.theme.FisioSolutionsTheme

@Composable
fun ErgonomicsDetailScreen(
    modifier: Modifier = Modifier,
    tipId: String = "tip_1",
    categoryName: String = "Ergonomia",
    tipTitle: String = "5 Dicas de Ergonomia para o seu Home Office",
    imageResId: Int = R.drawable.ergonomia_escritorio,
    imageUrl: String? = null,
    content: String = "Conteúdo detalhado da dica de ergonomia...",
    userName: String = "John Doe",
    userProfession: String = "Analista de Desenvolvimento de Software",
    isAdmin: Boolean = AppState.currentUser?.isAdmin == true,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToErgonomicsList: () -> Unit = {},
    onNavigateToMyList: () -> Unit = {},
    onNavigateToEditAccount: () -> Unit = {},
    onSwitchUser: () -> Unit = {}
) {
    val context = LocalContext.current
    val ergonomicsRepository = remember { ErgonomicsRepository.getInstance(context) }
    val scrollState = rememberScrollState()

    val liveTip = AppState.getErgonomicsTipById(tipId)
    val currentTitle = liveTip?.title ?: tipTitle
    val currentCategory = liveTip?.category ?: categoryName
    val currentContent = liveTip?.content ?: content
    val currentImageUrl = liveTip?.imageUrl ?: imageUrl
    val currentFallbackRes = liveTip?.imageResId ?: imageResId

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val resolvedImageResId = remember(currentImageUrl, currentCategory, currentFallbackRes) {
        getErgonomicsTipDrawableRes(
            context = context,
            imageRef = currentImageUrl,
            category = currentCategory,
            fallbackResId = currentFallbackRes
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isAdmin) 72.dp else 0.dp)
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
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FisioHomeButton(onClick = onNavigateToHome)

                    Spacer(modifier = Modifier.width(16.dp))

                    val breadcrumbItems = remember(currentCategory, currentTitle, onNavigateToErgonomicsList) {
                        listOf(
                            BreadcrumbItem(
                                title = currentCategory,
                                onClick = onNavigateToErgonomicsList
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

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = currentTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 26.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = resolvedImageResId),
                        contentDescription = currentTitle,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = currentContent,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 32.sp,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Justify
                )

                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        if (isAdmin && liveTip != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showEditDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics {
                                contentDescription = "Editar dica $currentTitle. Botão."
                            }
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Editar", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showDeleteConfirm = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE53935),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics {
                                contentDescription = "Excluir dica $currentTitle. Botão."
                            }
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Excluir", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showEditDialog && liveTip != null && isAdmin) {
            ErgonomicsTipFormDialog(
                initialTip = liveTip,
                defaultCategory = liveTip.category,
                onDismiss = { showEditDialog = false },
                onGenerateByIa = null,
                onConfirm = { updatedTitle, updatedContent, updatedCategory ->
                    ergonomicsRepository.updateTip(
                        numericId = liveTip.numericId,
                        title = updatedTitle,
                        content = updatedContent,
                        category = updatedCategory,
                        imageUrl = liveTip.imageUrl
                    ) {
                        showEditDialog = false
                    }
                }
            )
        }

        if (showDeleteConfirm && liveTip != null && isAdmin) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = {
                    Text(
                        text = "Excluir Dica de Ergonomia",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Text("Deseja realmente excluir a dica \"${liveTip.title}\"?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            ergonomicsRepository.deleteTip(liveTip.numericId) {
                                showDeleteConfirm = false
                                onNavigateToErgonomicsList()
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
                        onClick = { showDeleteConfirm = false },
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

@Preview(showBackground = true)
@Composable
fun ErgonomicsDetailScreenLightPreview() {
    FisioSolutionsTheme(darkTheme = false) {
        ErgonomicsDetailScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun ErgonomicsDetailScreenDarkPreview() {
    FisioSolutionsTheme(darkTheme = true) {
        ErgonomicsDetailScreen(isDarkTheme = true)
    }
}
