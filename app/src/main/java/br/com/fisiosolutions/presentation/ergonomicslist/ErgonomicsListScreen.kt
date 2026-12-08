package br.com.fisiosolutions.presentation.ergonomicslist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.data.ErgonomicsTip
import br.com.fisiosolutions.data.repository.ErgonomicsRepository
import br.com.fisiosolutions.presentation.components.ExpandableHeader
import br.com.fisiosolutions.presentation.components.FisioHomeButton
import br.com.fisiosolutions.presentation.components.FisioSelectInput
import br.com.fisiosolutions.presentation.theme.FisioSolutionsTheme

@Composable
fun ErgonomicsListScreen(
    modifier: Modifier = Modifier,
    userName: String = "John Doe",
    userProfession: String = "Analista de Desenvolvimento de Software",
    isAdmin: Boolean = AppState.currentUser?.isAdmin == true,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToDetail: (String) -> Unit = {},
    onNavigateToExerciseSearch: () -> Unit = {},
    onNavigateToMyList: () -> Unit = {},
    onNavigateToEditAccount: () -> Unit = {},
    onSwitchUser: () -> Unit = {},
    onCreateTip: (title: String, content: String, category: String) -> Unit = { _, _, _ -> }
) {
    var selectedTab by remember { mutableIntStateOf(1) }
    var showAddDialog by remember { mutableStateOf(false) }
    var tipToEdit by remember { mutableStateOf<ErgonomicsTip?>(null) }
    var tipToDelete by remember { mutableStateOf<ErgonomicsTip?>(null) }

    val categories = AppState.ergonomicsCategories
    var selectedCategory by remember { mutableStateOf(AppState.currentSelectedErgonomicsCategory) }

    val context = LocalContext.current
    val ergonomicsRepository = remember {
        ErgonomicsRepository.getInstance(context)
    }

    val filteredTips = AppState.allErgonomicsTips.filter {
        it.category.equals(selectedCategory, ignoreCase = true)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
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

            Spacer(modifier = Modifier.height(12.dp))

            // Top Controls Header: Home Button & Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FisioHomeButton(onClick = onNavigateToHome)

                Spacer(modifier = Modifier.width(16.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                selectedTab = 0
                                onNavigateToExerciseSearch()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Exercícios",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (selectedTab == 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(3.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedTab = 1 }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Ergonomia",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (selectedTab == 1) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(3.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FisioSelectInput(
                    options = categories,
                    selectedOption = selectedCategory,
                    onOptionSelected = {
                        selectedCategory = it
                        AppState.currentSelectedErgonomicsCategory = it
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = if (isAdmin) Arrangement.SpaceBetween else Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Total de Dicas: ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = filteredTips.size.toString(),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (isAdmin) {
                    Text(
                        text = "Modo Admin (CRUD)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(28.dp),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = if (isAdmin) 88.dp else 28.dp
                )
            ) {
                items(
                    items = filteredTips,
                    key = { it.id }
                ) { tip ->
                    ErgonomicsTipItem(
                        tip = tip,
                        isAdmin = isAdmin,
                        onItemClick = { onNavigateToDetail(tip.id) },
                        onAdminEdit = { tipToEdit = tip },
                        onAdminDelete = { tipToDelete = tip }
                    )
                }
            }
        }

        // Botão flutuante exclusivo para Admin cadastrar nova dica
        if (isAdmin) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
                    .semantics {
                        contentDescription = "Cadastrar nova dica de ergonomia. Botão."
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        }

        // Modal Admin: Nova Dica de Ergonomia
        if (showAddDialog && isAdmin) {
            ErgonomicsTipFormDialog(
                initialTip = null,
                defaultCategory = selectedCategory,
                onDismiss = { showAddDialog = false },
                onGenerateByIa = { professionForIa, catForIa, onFinished ->
                    ergonomicsRepository.generateTipByIaForAdmin(
                        targetProfession = professionForIa,
                        category = catForIa
                    ) {
                        selectedCategory = catForIa
                        AppState.currentSelectedErgonomicsCategory = catForIa
                        onFinished()
                        showAddDialog = false
                    }
                },
                onConfirm = { title, content, category ->
                    onCreateTip(title, content, category)
                    selectedCategory = category
                    AppState.currentSelectedErgonomicsCategory = category
                    showAddDialog = false
                }
            )
        }

        // Modal Admin: Editar Dica de Ergonomia
        val targetEdit = tipToEdit
        if (targetEdit != null && isAdmin) {
            ErgonomicsTipFormDialog(
                initialTip = targetEdit,
                defaultCategory = targetEdit.category,
                onDismiss = { tipToEdit = null },
                onGenerateByIa = null,
                onConfirm = { title, content, category ->
                    ergonomicsRepository.updateTip(
                        numericId = targetEdit.numericId,
                        title = title,
                        content = content,
                        category = category,
                        imageUrl = targetEdit.imageUrl
                    ) {
                        tipToEdit = null
                    }
                }
            )
        }

        // Modal Admin: Confirmar Exclusão de Dica
        val targetDelete = tipToDelete
        if (targetDelete != null && isAdmin) {
            AlertDialog(
                onDismissRequest = { tipToDelete = null },
                title = {
                    Text(
                        text = "Excluir Dica de Ergonomia",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Text("Deseja realmente excluir a dica \"${targetDelete.title}\"?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            ergonomicsRepository.deleteTip(targetDelete.numericId) {
                                tipToDelete = null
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
                        onClick = { tipToDelete = null },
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
fun ErgonomicsTipFormDialog(
    initialTip: ErgonomicsTip? = null,
    defaultCategory: String = "Escritório",
    onDismiss: () -> Unit,
    onGenerateByIa: ((profession: String, category: String, onFinished: () -> Unit) -> Unit)? = null,
    onConfirm: (title: String, content: String, category: String) -> Unit
) {
    val isEdit = initialTip != null
    var tipTitle by remember { mutableStateOf(initialTip?.title ?: "") }
    var tipContent by remember { mutableStateOf(initialTip?.content ?: "") }
    var tipCategory by remember { mutableStateOf(initialTip?.category ?: defaultCategory) }
    var targetProfessionIa by remember { mutableStateOf("Analista de Desenvolvimento") }
    var isGeneratingAiTip by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = { if (!isGeneratingAiTip) onDismiss() },
        title = {
            Text(
                text = if (isEdit) "Editar Dica de Ergonomia" else "Nova Dica de Ergonomia",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FisioSelectInput(
                    options = AppState.ergonomicsCategories,
                    selectedOption = tipCategory,
                    onOptionSelected = { tipCategory = it },
                    label = "Categoria",
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isEdit && onGenerateByIa != null) {
                    OutlinedTextField(
                        value = targetProfessionIa,
                        onValueChange = { targetProfessionIa = it },
                        label = { Text("Profissão alvo (para gerar via IA)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            if (!isGeneratingAiTip) {
                                isGeneratingAiTip = true
                                onGenerateByIa(targetProfessionIa.trim().ifBlank { "Profissional" }, tipCategory) {
                                    isGeneratingAiTip = false
                                }
                            }
                        },
                        enabled = !isGeneratingAiTip,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isGeneratingAiTip) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gerando dica por IA...")
                        } else {
                            Text("Gerar Automaticamente por IA")
                        }
                    }

                    HorizontalDivider()
                }

                OutlinedTextField(
                    value = tipTitle,
                    onValueChange = {
                        tipTitle = it
                        errorMessage = null
                    },
                    label = { Text("Título da Dica *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = tipContent,
                    onValueChange = {
                        tipContent = it
                        errorMessage = null
                    },
                    label = { Text("Orientações e Passos *") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 7
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFD32F2F),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tipTitle.trim().isBlank() || tipContent.trim().isBlank()) {
                        errorMessage = "Preencha o título e as orientações da dica."
                    } else {
                        onConfirm(tipTitle.trim(), tipContent.trim(), tipCategory)
                    }
                },
                enabled = !isGeneratingAiTip,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isEdit) "Salvar Alterações" else "Salvar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isGeneratingAiTip
            ) {
                Text("Cancelar")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun ErgonomicsTipItem(
    tip: ErgonomicsTip,
    isAdmin: Boolean = false,
    onItemClick: () -> Unit,
    onAdminEdit: () -> Unit = {},
    onAdminDelete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageResId = tip.getImageResId(context)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = tip.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
                fontSize = 17.sp,
                lineHeight = 24.sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = tip.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        if (isAdmin) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onAdminEdit,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .semantics {
                            contentDescription = "Editar dica ${tip.title}. Botão."
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Editar",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onAdminDelete,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFE53935)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .semantics {
                            contentDescription = "Excluir dica ${tip.title}. Botão."
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Excluir",
                        color = Color(0xFFE53935),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ErgonomicsListScreenLightPreview() {
    FisioSolutionsTheme(darkTheme = false) {
        ErgonomicsListScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun ErgonomicsListScreenDarkPreview() {
    FisioSolutionsTheme(darkTheme = true) {
        ErgonomicsListScreen(isDarkTheme = true)
    }
}
