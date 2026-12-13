package br.com.fisiosolutions.presentation.register

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fisiosolutions.R
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.data.repository.AuthRepository
import br.com.fisiosolutions.presentation.components.FisioLogo
import br.com.fisiosolutions.presentation.theme.FisioSolutionsTheme
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToUserArea: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository.getInstance(context) }

    // Estado do fluxo em 2 passos: null = Seleção de Perfil; "cliente" / "admin" = Formulário de Cadastro
    var selectedRole by remember { mutableStateOf<String?>(null) }

    // Foto de perfil selecionada
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
    }

    var fullName by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var profession by remember { mutableStateOf("") }
    var matricula by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var generalError by remember { mutableStateOf<String?>(null) }

    // Erros específicos de cada campo
    var nameError by remember { mutableStateOf<String?>(null) }
    var birthError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var professionError by remember { mutableStateOf<String?>(null) }
    var matriculaError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    // Converte a Uri da foto selecionada em um ImageBitmap para exibição
    val profileBitmap = remember(profileImageUri) {
        profileImageUri?.let { uri ->
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source).asImageBitmap()
                } else {
                    @Suppress("DEPRECATION")
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Logo @fisio_solutions_logo.xml
                FisioLogo()

                Spacer(modifier = Modifier.height(20.dp))

                // Banner de Erro Geral
                if (generalError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFEBEE))
                            .border(1.dp, Color(0xFFEF5350), RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Aviso de erro",
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = generalError ?: "",
                                color = Color(0xFFC62828),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (selectedRole == null) {
                    // =========================================================
                    // PASSO 1: ESCOLHA DO NÍVEL DE CREDENCIAL (ROLE SELECTION)
                    // =========================================================
                    Text(
                        text = "Escolha seu Perfil de Acesso",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Selecione o tipo de conta que deseja criar para continuar o cadastro.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Lista Vertical com Cards Estilizados como Documentos de Identidade (ID CARDs)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Card 1: Cliente / Paciente
                        IdRoleCard(
                            roleTitle = "Cliente",
                            roleTag = "CLIENTE",
                            roleDescription = "Acesso completo a treinos preventivos, playlists de exercícios para sua profissão e orientações de ergonomia com IA.",
                            icon = Icons.Default.Person,
                            badgeColor = MaterialTheme.colorScheme.primary,
                            onSelect = {
                                selectedRole = "cliente"
                                generalError = null
                            }
                        )

                        // Card 2: Administrador / Gestor
                        IdRoleCard(
                            roleTitle = "Funcionário",
                            roleTag = "ADMIN",
                            roleDescription = "Acesso administrativo para gestão da plataforma, publicação de exercícios, acompanhamento técnico e relatórios.",
                            icon = Icons.Default.Star,
                            badgeColor = Color(0xFFD97706), // Amber Gold Accent
                            onSelect = {
                                selectedRole = "admin"
                                generalError = null
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botão Voltar para Login
                    OutlinedButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "Já tenho uma conta / Entrar",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                } else {
                    // =========================================================
                    // PASSO 2: FORMULÁRIO DE CADASTRO PARA O PERFIL SELECIONADO
                    // =========================================================

                    // Cabeçalho com o perfil selecionado e opção de trocar
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedRole == "admin") Color(0xFFFEF3C7) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selectedRole == "admin") Color(0xFFF59E0B) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (selectedRole == "admin") Icons.Default.Star else Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (selectedRole == "admin") Color(0xFFB45309) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (selectedRole == "admin") "Perfil: Funcionário" else "Perfil: Cliente",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "Trocar",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { selectedRole = null }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Seção de Foto de Perfil (Presente em Ambos os Perfis)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileBitmap != null) {
                                Image(
                                    bitmap = profileBitmap,
                                    contentDescription = "Foto de perfil selecionada",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { photoPickerLauncher.launch("image/*") },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = if (profileImageUri != null) "Alterar Foto" else "Selecionar Foto de Perfil",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 1. Nome Completo Input
                    RegisterTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            nameError = null
                            generalError = null
                        },
                        label = "Nome Completo",
                        placeholder = "Ex: John Doe Da Silva",
                        semanticLabel = "Preencha seu nome completo neste campo.",
                        isError = nameError != null,
                        supportingText = nameError,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            keyboardType = KeyboardType.Text
                        ),
                        onClear = {
                            fullName = ""
                            nameError = null
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Data de Nascimento Input
                    RegisterTextField(
                        value = birthDate,
                        onValueChange = { newValue ->
                            val digits = newValue.filter { it.isDigit() }
                            if (digits.length <= 8) {
                                birthDate = digits
                                birthError = null
                                generalError = null
                            }
                        },
                        label = "Data de Nascimento",
                        placeholder = "Ex: DD/MM/AAAA",
                        semanticLabel = "Preencha sua data de nascimento começando pelo dia, depois mês e ano.",
                        isError = birthError != null,
                        supportingText = birthError,
                        visualTransformation = DateVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        onClear = {
                            birthDate = ""
                            birthError = null
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. E-mail Input
                    RegisterTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                            generalError = null
                        },
                        label = "E-mail",
                        placeholder = "Ex: JohnDoe@gmail.com",
                        semanticLabel = "Preencha o e-mail que deseja cadastrar neste campo.",
                        isError = emailError != null,
                        supportingText = emailError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        onClear = {
                            email = ""
                            emailError = null
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Profissão Input (Apenas para perfil Cliente)
                    if (selectedRole != "admin") {
                        RegisterTextField(
                            value = profession,
                            onValueChange = {
                                profession = it
                                professionError = null
                                generalError = null
                            },
                            label = "Profissão",
                            placeholder = "Ex: Analista de Desenvolvimento...",
                            semanticLabel = "Preencha sua profissão neste campo.",
                            isError = professionError != null,
                            supportingText = professionError,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                keyboardType = KeyboardType.Text
                            ),
                            onClear = {
                                profession = ""
                                professionError = null
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 5. Matrícula de Funcionário (EXCLUSIVO PARA PERFIL ADMIN)
                    if (selectedRole == "admin") {
                        Spacer(modifier = Modifier.height(16.dp))
                        RegisterTextField(
                            value = matricula,
                            onValueChange = { newValue ->
                                val digits = newValue.filter { it.isDigit() }
                                if (digits.length <= 8) {
                                    matricula = digits
                                    matriculaError = null
                                    generalError = null
                                }
                            },
                            label = "Matrícula de Funcionário (8 dígitos)",
                            placeholder = "Ex: 12345678",
                            semanticLabel = "Insira a matrícula de funcionário com exatamente 8 dígitos numéricos.",
                            isError = matriculaError != null,
                            supportingText = matriculaError ?: "Campo obrigatório para funcionários",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            onClear = {
                                matricula = ""
                                matriculaError = null
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 6. Senha Input
                    TextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                            confirmPasswordError = null
                            generalError = null
                        },
                        label = {
                            Text(
                                text = "Senha",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        placeholder = {
                            Text(
                                text = "Digite sua senha",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        isError = passwordError != null,
                        supportingText = if (passwordError != null) {
                            { Text(passwordError ?: "", color = MaterialTheme.colorScheme.error) }
                        } else null,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .semantics {
                                stateDescription = "Insira a senha desejada"
                            },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedIndicatorColor = if (passwordError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                            unfocusedIndicatorColor = if (passwordError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    painter = painterResource(id = if (passwordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye),
                                    contentDescription = if (passwordVisible) "Ocultar senha" else "Exibir senha",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 7. Confirmar Senha Input
                    TextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordError = null
                            generalError = null
                        },
                        label = {
                            Text(
                                text = "Confirmar Senha",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        placeholder = {
                            Text(
                                text = "Confirme sua senha",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        isError = confirmPasswordError != null,
                        supportingText = if (confirmPasswordError != null) {
                            { Text(confirmPasswordError ?: "", color = MaterialTheme.colorScheme.error) }
                        } else null,
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .semantics {
                                contentDescription = "Repita nesse campo a mesma senha que cadastrou no campo de senha."
                            },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedIndicatorColor = if (confirmPasswordError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                            unfocusedIndicatorColor = if (confirmPasswordError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    painter = painterResource(id = if (confirmPasswordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye),
                                    contentDescription = if (confirmPasswordVisible) "Ocultar senha" else "Exibir senha",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Primary Button "Cadastrar"
                    Button(
                        onClick = {
                            var hasError = false

                            if (fullName.isBlank()) {
                                nameError = "Nome completo é obrigatório."
                                hasError = true
                            }
                            if (birthDate.length < 8) {
                                birthError = "Data de nascimento inválida (DD/MM/AAAA)."
                                hasError = true
                            }
                            if (email.isBlank()) {
                                emailError = "E-mail é obrigatório."
                                hasError = true
                            } else if (!authRepository.isValidEmail(email)) {
                                emailError = "Formato de e-mail inválido."
                                hasError = true
                            }
                            if (selectedRole != "admin") {
                                if (profession.isBlank()) {
                                    professionError = "Profissão é obrigatória."
                                    hasError = true
                                }
                            }
                            if (selectedRole == "admin") {
                                if (matricula.isBlank() || matricula.length != 8 || !matricula.all { it.isDigit() }) {
                                    matriculaError = "A matrícula do funcionário deve ter exatamente 8 dígitos numéricos."
                                    hasError = true
                                }
                            }
                            if (password.length < 6) {
                                passwordError = "A senha deve ter no mínimo 6 caracteres."
                                hasError = true
                            }
                            if (password != confirmPassword) {
                                confirmPasswordError = "As senhas não coincidem."
                                hasError = true
                            }

                            if (hasError) return@Button

                            isLoading = true
                            generalError = null

                            val formattedBirthDate = if (birthDate.length == 8) {
                                "${birthDate.substring(0, 2)}/${birthDate.substring(2, 4)}/${birthDate.substring(4, 8)}"
                            } else {
                                birthDate
                            }

                            val finalProfession = if (selectedRole == "admin") "Funcionário" else profession

                            coroutineScope.launch {
                                val result = authRepository.register(
                                    fullName = fullName,
                                    birthDate = formattedBirthDate,
                                    email = email,
                                    profession = finalProfession,
                                    password = password,
                                    confirmPassword = confirmPassword,
                                    role = selectedRole ?: "cliente",
                                    matricula = if (selectedRole == "admin") matricula else null,
                                    profilePictureUrl = profileImageUri?.toString()
                                )
                                isLoading = false

                                if (result.success && result.user != null) {
                                    AppState.currentUser = result.user
                                    onNavigateToUserArea()
                                } else {
                                    generalError = result.errorMessage
                                        ?: "Erro ao criar conta. Verifique os dados e tente novamente."
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .shadow(4.dp, shape = RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedRole == "admin") Color(0xFFD97706) else MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = if (selectedRole == "admin") "Cadastrar Funcionário" else "Cadastrar Cliente",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Secondary Button "Voltar para seleção de perfil"
                    Button(
                        onClick = { selectedRole = null },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .shadow(4.dp, shape = RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    ) {
                        Text(
                            text = "Voltar para Escolha de Perfil",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Green Bottom Background Graphic
            val secondaryColor = MaterialTheme.colorScheme.secondary

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clearAndSetSemantics { }
                ) {
                    val w = size.width
                    val h = size.height

                    val wavePath = Path().apply {
                        moveTo(0f, h * 0.4f)
                        cubicTo(
                            w * 0.35f, 0f,
                            w * 0.65f, h * 0.8f,
                            w, h * 0.2f
                        )
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(
                        path = wavePath,
                        color = secondaryColor
                    )
                }
            }
        }
    }
}

/**
 * Componente do Card de Seleção de Perfil estilizado no formato de Documento de Identidade (ID CARD).
 */
@Composable
private fun IdRoleCard(
    roleTitle: String,
    roleTag: String,
    roleDescription: String,
    icon: ImageVector,
    badgeColor: Color,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Faixa Superior (Topo do Documento de Identidade)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            // Corpo do Documento de Identidade
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Foto de Perfil / Moldura do Avatar no Documento
                Box(
                    modifier = Modifier
                        .size(76.dp, 92.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F5F9))
                        .border(1.5.dp, Color(0xFF94A3B8), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = roleTitle,
                        tint = badgeColor,
                        modifier = Modifier.size(46.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Informações e Descrição Central
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = roleTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = Color(0xFF0F172A)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = roleDescription,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Linha Decorativa de Assinatura
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fisio Solutions ✓",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Simulação Visual de Código de Barras (Barcode)
                Canvas(
                    modifier = Modifier
                        .width(24.dp)
                        .height(80.dp)
                ) {
                    val barColor = Color(0xFF1E293B)
                    val height = size.height
                    val barPattern = listOf(3f, 1f, 4f, 2f, 1f, 3f, 2f, 4f, 1f, 2f, 3f, 1f)
                    var currentX = 0f
                    var isBar = true
                    for (barWidth in barPattern) {
                        if (isBar) {
                            drawRect(
                                color = barColor,
                                topLeft = Offset(currentX, 0f),
                                size = Size(barWidth * 1.2f, height)
                            )
                        }
                        currentX += barWidth * 1.2f + 1.2f
                        isBar = !isBar
                    }
                }
            }

            // Botão Inferior do Card para Avançar ao Formulário
            Button(
                onClick = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(42.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = badgeColor,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Cadastrar como $roleTitle",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun RegisterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    semanticLabel: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onClear: () -> Unit
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        },
        placeholder = { Text(text = placeholder) },
        singleLine = true,
        isError = isError,
        supportingText = if (supportingText != null) {
            { Text(text = supportingText, color = MaterialTheme.colorScheme.error) }
        } else null,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .semantics {
                stateDescription = semanticLabel
            },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
            unfocusedIndicatorColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpar $label",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    )
}

/**
 * VisualTransformation for formatting digits DDMMYYYY into DD/MM/AAAA.
 */
private class DateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 8) text.text.substring(0, 8) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 1 || i == 3) out += "/"
        }

        val offsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 1) return offset
                if (offset <= 3) return offset + 1
                if (offset <= 8) return offset + 2
                return 10
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 5) return offset - 1
                if (offset <= 10) return offset - 2
                return 8
            }
        }

        return TransformedText(AnnotatedString(out), offsetTranslator)
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenRoleSelectionPreview() {
    FisioSolutionsTheme(darkTheme = false) {
        RegisterScreen(
            onNavigateToLogin = {},
            onNavigateToUserArea = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenDarkPreview() {
    FisioSolutionsTheme(darkTheme = true) {
        RegisterScreen(
            onNavigateToLogin = {},
            onNavigateToUserArea = {}
        )
    }
}
