package com.example.ternakku.local.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.local.TokenManager
import com.example.ternakku.local.ui.screens.DetailKatalogScreen
import com.example.ternakku.local.ui.screens.FormKatalogScreen
import com.example.ternakku.local.ui.screens.HomeScreen
import com.example.ternakku.local.ui.screens.LoginScreen
import com.example.ternakku.local.ui.screens.RegisterScreen
import com.example.ternakku.repository.TernakRepository
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.KatalogViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Detail : Screen("detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail/$hewanId"
    }
    data object CreateForm : Screen("form_create")
    data object EditForm : Screen("form_edit/{hewanId}") {
        fun createRoute(hewanId: Int) = "form_edit/$hewanId"
    }
}

@Composable
fun AppNavigation(
    repository: TernakRepository,
    tokenManager: TokenManager
) {
    val startDestination by produceState<String?>(initialValue = null) {
        val savedToken = tokenManager.getToken()
        value = if (!savedToken.isNullOrBlank()) Screen.Home.route else Screen.Login.route
    }

    if (startDestination == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.provideFactory(repository))
    val katalogViewModel: KatalogViewModel = viewModel(factory = KatalogViewModel.provideFactory(repository))

    val navigateToLoginClearStack: () -> Unit = {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination!!
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                katalogViewModel = katalogViewModel,
                authViewModel = authViewModel,
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.Detail.createRoute(hewanId))
                },
                onNavigateToCreate = {
                    navController.navigate(Screen.CreateForm.route)
                },
                onSessionExpiredOrLogout = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailKatalogScreen(
                hewanId = hewanId,
                katalogViewModel = katalogViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditForm.createRoute(id))
                },
                onSessionExpired = navigateToLoginClearStack
            )
        }

        composable(Screen.CreateForm.route) {
            FormKatalogScreen(
                hewanId = null,
                katalogViewModel = katalogViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSessionExpired = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.EditForm.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            FormKatalogScreen(
                hewanId = hewanId,
                katalogViewModel = katalogViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSessionExpired = navigateToLoginClearStack
            )
        }
    }
}