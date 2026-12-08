package br.com.fisiosolutions.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.fisiosolutions.R
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.data.local.SessionManager
import br.com.fisiosolutions.data.repository.ErgonomicsRepository
import br.com.fisiosolutions.data.repository.ExerciseRepository
import br.com.fisiosolutions.presentation.editaccount.EditAccountScreen
import br.com.fisiosolutions.presentation.ergonomicsdetail.ErgonomicsDetailScreen
import br.com.fisiosolutions.presentation.ergonomicslist.ErgonomicsListScreen
import br.com.fisiosolutions.presentation.exercisedetail.ExerciseDetailScreen
import br.com.fisiosolutions.presentation.exerciselist.ExerciseListScreen
import br.com.fisiosolutions.presentation.login.LoginScreen
import br.com.fisiosolutions.presentation.myexercises.MyExercisesScreen
import br.com.fisiosolutions.presentation.myexercises.PlaylistDetailScreen
import br.com.fisiosolutions.presentation.register.RegisterScreen
import br.com.fisiosolutions.presentation.userarea.UserAreaScreen

@Composable
fun FisioNavGraph(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = "login"
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val exerciseRepository = remember { ExerciseRepository.getInstance(context) }
    val ergonomicsRepository = remember { ErgonomicsRepository.getInstance(context) }

    LaunchedEffect(Unit) {
        if (AppState.currentUser == null && sessionManager.isLoggedIn()) {
            AppState.currentUser = sessionManager.getCurrentUser()
        }
        exerciseRepository.syncCatalogAndPlaylists()
        ergonomicsRepository.syncTips()
    }

    LaunchedEffect(AppState.currentUser?.id, AppState.currentUser?.role) {
        if (AppState.currentUser != null) {
            exerciseRepository.syncCatalogAndPlaylists()
            ergonomicsRepository.syncTips()
        }
    }

    val handleLogout: () -> Unit = {
        sessionManager.clearSession()
        AppState.clearUserState()
        navController.navigate("login") {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(
                onNavigateToUserArea = {
                    navController.navigate("userArea") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onNavigateToUserArea = {
                    navController.navigate("userArea") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("userArea") {
            val user = AppState.currentUser ?: sessionManager.getCurrentUser()
            UserAreaScreen(
                userName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                userProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isAdmin = user?.isAdmin == true,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateToMyList = { navController.navigate("myList") },
                onNavigateToPlaylistDetail = { playlistId -> navController.navigate("playlistDetail/$playlistId") },
                onNavigateToEditAccount = { navController.navigate("editAccount") },
                onNavigateToExerciseSearch = { navController.navigate("exerciseList") },
                onNavigateToTutorial = { exerciseId: String -> navController.navigate("exerciseDetail/$exerciseId") },
                onNavigateToErgonomicsList = { navController.navigate("ergonomics") },
                onSwitchUser = handleLogout
            )
        }
        composable("exerciseList") {
            val user = AppState.currentUser ?: sessionManager.getCurrentUser()
            ExerciseListScreen(
                userName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                userProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isAdmin = user?.isAdmin == true,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateToHome = {
                    navController.navigate("userArea") {
                        popUpTo("userArea") { inclusive = true }
                    }
                },
                onNavigateToDetail = { exerciseId -> navController.navigate("exerciseDetail/$exerciseId") },
                onNavigateToErgonomics = {
                    navController.navigate("ergonomics") {
                        popUpTo("userArea") { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToMyList = { navController.navigate("myList") },
                onNavigateToEditAccount = { navController.navigate("editAccount") },
                onSwitchUser = handleLogout
            )
        }
        composable(
            route = "exerciseDetail/{exerciseId}",
            arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getString("exerciseId") ?: "coluna_1"
            val exercise = AppState.getExerciseById(exerciseId)

            val categoryName = exercise?.category ?: AppState.currentSelectedCategory
            val exerciseTitle = exercise?.title ?: "Alongamento da coluna"
            val tutorialTitle = exercise?.tutorialTitle ?: "ALONGAMENTO DE QUADRIL E LOMBAR"
            val imageResId = exercise?.getImageResId(isVertical = false) ?: R.drawable.coluna_placeholder_horizontal
            val instructions = exercise?.instructions ?: "Instruções do exercício..."
            val videoUrl = exercise?.videoUrl
            val duracaoSegundos = exercise?.duracaoSegundos ?: 30
            val repeticaoSugerida = exercise?.repeticaoSugerida ?: "10 a 12 repetições"

            if (exercise != null) {
                AppState.currentSelectedCategory = exercise.category
            }

            val user = AppState.currentUser ?: sessionManager.getCurrentUser()

            ExerciseDetailScreen(
                exerciseId = exerciseId,
                exerciseTitle = exerciseTitle,
                categoryName = categoryName,
                tutorialTitle = tutorialTitle,
                imageResId = imageResId,
                instructions = instructions,
                videoUrl = videoUrl,
                duracaoSegundos = duracaoSegundos,
                repeticaoSugerida = repeticaoSugerida,
                userName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                userProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isAdmin = user?.isAdmin == true,
                isDarkTheme = isDarkTheme,
                initialIsSaved = exercise?.isSaved == true,
                initialIsCompleted = exercise?.isCompletedToday == true,
                onToggleTheme = onToggleTheme,
                onNavigateToHome = {
                    navController.navigate("userArea") {
                        popUpTo("userArea") { inclusive = true }
                    }
                },
                onNavigateToExerciseList = {
                    navController.navigate("exerciseList") {
                        popUpTo("userArea")
                    }
                },
                onNavigateToMyList = { navController.navigate("myList") },
                onNavigateToEditAccount = { navController.navigate("editAccount") },
                onSwitchUser = handleLogout
            )
        }
        composable("ergonomics") {
            val user = AppState.currentUser ?: sessionManager.getCurrentUser()
            ErgonomicsListScreen(
                userName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                userProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isAdmin = user?.isAdmin == true,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateToHome = {
                    navController.navigate("userArea") {
                        popUpTo("userArea") { inclusive = true }
                    }
                },
                onNavigateToDetail = { tipId -> navController.navigate("ergonomicsDetail/$tipId") },
                onNavigateToExerciseSearch = {
                    navController.navigate("exerciseList") {
                        popUpTo("userArea") { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToMyList = { navController.navigate("myList") },
                onNavigateToEditAccount = { navController.navigate("editAccount") },
                onSwitchUser = handleLogout,
                onCreateTip = { title, content, category ->
                    ergonomicsRepository.createTip(title, content, category)
                }
            )
        }
        composable(
            route = "ergonomicsDetail/{tipId}",
            arguments = listOf(navArgument("tipId") { type = NavType.StringType })
        ) { backStackEntry ->
            val tipId = backStackEntry.arguments?.getString("tipId") ?: "tip_1"
            val tip = AppState.getErgonomicsTipById(tipId)
            val categoryName = tip?.category ?: "Ergonomia"
            val tipTitle = tip?.title ?: "Dica de Ergonomia"
            val imageUrl = tip?.imageUrl
            val imageResId = tip?.imageResId ?: R.drawable.ergonomia_escritorio
            val content = tip?.content ?: "Conteúdo detalhado da dica de ergonomia..."
            val user = AppState.currentUser ?: sessionManager.getCurrentUser()

            ErgonomicsDetailScreen(
                tipId = tipId,
                categoryName = categoryName,
                tipTitle = tipTitle,
                imageResId = imageResId,
                imageUrl = imageUrl,
                content = content,
                userName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                userProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isAdmin = user?.isAdmin == true,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateToHome = {
                    navController.navigate("userArea") {
                        popUpTo("userArea") { inclusive = true }
                    }
                },
                onNavigateToErgonomicsList = {
                    navController.navigate("ergonomics") {
                        popUpTo("userArea")
                    }
                },
                onNavigateToMyList = { navController.navigate("myList") },
                onNavigateToEditAccount = { navController.navigate("editAccount") },
                onSwitchUser = handleLogout
            )
        }
        composable("myList") {
            val user = AppState.currentUser ?: sessionManager.getCurrentUser()
            MyExercisesScreen(
                userName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                userProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPlaylistDetail = { playlistId ->
                    navController.navigate("playlistDetail/$playlistId")
                },
                onNavigateToDetail = { exerciseId -> navController.navigate("exerciseDetail/$exerciseId") },
                onNavigateToEditAccount = { navController.navigate("editAccount") },
                onSwitchUser = handleLogout
            )
        }
        composable(
            route = "playlistDetail/{playlistId}",
            arguments = listOf(navArgument("playlistId") { type = NavType.IntType })
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getInt("playlistId") ?: 0
            val user = AppState.currentUser ?: sessionManager.getCurrentUser()
            PlaylistDetailScreen(
                playlistId = playlistId,
                userName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                userProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { exerciseId -> navController.navigate("exerciseDetail/$exerciseId") },
                onNavigateToEditAccount = { navController.navigate("editAccount") },
                onSwitchUser = handleLogout
            )
        }
        composable("editAccount") {
            val user = AppState.currentUser ?: sessionManager.getCurrentUser()
            EditAccountScreen(
                initialFullName = user?.fullName?.ifBlank { "Usuário Cadastrado" } ?: "Usuário Cadastrado",
                initialBirthDate = user?.birthDate ?: "",
                initialEmail = user?.email?.ifBlank { "usuario@email.com" } ?: "usuario@email.com",
                initialProfession = user?.profession?.ifBlank { "Paciente" } ?: "Paciente",
                isGoogleUser = user?.isGoogleUser == true,
                onNavigateBack = { navController.popBackStack() },
                onSaveSuccess = { updatedName, updatedBirth, updatedEmail, updatedProfession ->
                    val currentUser = AppState.currentUser ?: sessionManager.getCurrentUser()
                    if (currentUser != null) {
                        val updatedUser = currentUser.copy(
                            fullName = updatedName,
                            birthDate = if (currentUser.isGoogleUser) currentUser.birthDate else updatedBirth,
                            email = if (currentUser.isGoogleUser) currentUser.email else updatedEmail,
                            profession = updatedProfession
                        )
                        AppState.currentUser = updatedUser
                        sessionManager.updateUserProfile(updatedUser)
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}
