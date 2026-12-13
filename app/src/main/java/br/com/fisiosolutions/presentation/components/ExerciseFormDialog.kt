package br.com.fisiosolutions.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.domain.model.Exercise

@Composable
fun ExerciseFormDialog(
    initialExercise: Exercise? = null,
    defaultCategory: String = "Coluna",
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        category: String,
        objetivo: String,
        instructions: String,
        videoUrl: String?,
        repeticaoSugerida: String,
        duracaoSegundos: Int
    ) -> Unit
) {
    val isEdit = initialExercise != null

    var title by remember { mutableStateOf(initialExercise?.title ?: "") }
    var category by remember { mutableStateOf(initialExercise?.category ?: defaultCategory) }
    var objetivo by remember { mutableStateOf(initialExercise?.objetivo ?: "alongamento") }
    var instructions by remember { mutableStateOf(initialExercise?.instructions ?: "") }
    var videoUrl by remember { mutableStateOf(initialExercise?.videoUrl ?: "") }
    var repeticao by remember { mutableStateOf(initialExercise?.repeticaoSugerida ?: "10 a 12 repetições") }
    var duracaoText by remember { mutableStateOf((initialExercise?.duracaoSegundos ?: 30).toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEdit) "Editar Exercício" else "Novo Exercício",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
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
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text("Título do Exercício *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                FisioSelectInput(
                    options = AppState.categories,
                    selectedOption = category,
                    onOptionSelected = { category = it },
                    label = "Região do Corpo",
                    modifier = Modifier.fillMaxWidth()
                )

                FisioSelectInput(
                    options = AppState.exerciseObjectives,
                    selectedOption = objetivo,
                    onOptionSelected = { objetivo = it },
                    label = "Objetivo",
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = {
                        instructions = it
                        errorMessage = null
                    },
                    label = { Text("Instruções Passo a Passo *") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = repeticao,
                    onValueChange = { repeticao = it },
                    label = { Text("Repetição Sugerida") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = duracaoText,
                    onValueChange = { input ->
                        duracaoText = input.filter { it.isDigit() }
                    },
                    label = { Text("Duração (segundos)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("URL do Vídeo YouTube (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFD32F2F),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isBlank()) {
                        errorMessage = "Informe o título do exercício."
                        return@Button
                    }
                    if (instructions.trim().isBlank()) {
                        errorMessage = "Informe as instruções passo a passo."
                        return@Button
                    }
                    val duracao = duracaoText.toIntOrNull()?.takeIf { it > 0 } ?: 30
                    onConfirm(
                        title.trim(),
                        category,
                        objetivo,
                        instructions.trim(),
                        videoUrl.trim().ifBlank { null },
                        repeticao.trim().ifBlank { "10 a 12 repetições" },
                        duracao
                    )
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isEdit) "Salvar Alterações" else "Cadastrar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    )
}

