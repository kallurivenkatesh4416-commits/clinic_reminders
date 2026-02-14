package com.example.clinicreminders.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.clinicreminders.AppContainer
import com.example.clinicreminders.ui.screens.LoginScreen
import com.example.clinicreminders.ui.screens.PatientDetailScreen
import com.example.clinicreminders.ui.screens.PatientsScreen
import com.example.clinicreminders.ui.screens.ReportsScreen

@Composable
fun ClinicNavGraph(
    container: AppContainer,
    isLoggedIn: Boolean,
) {
    val navController = rememberNavController()
    val startDestination = if (isLoggedIn) "patients" else "login"

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            navController.navigate("patients") {
                popUpTo("login") { inclusive = true }
            }
        } else {
            navController.navigate("login") {
                popUpTo("patients") { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable("login") {
            LoginScreen(
                authRepository = container.authRepository,
                onLoginSuccess = {
                    navController.navigate("patients") {
                        popUpTo("login") { inclusive = true }
                    }
                },
            )
        }

        composable("patients") {
            PatientsScreen(
                patientRepository = container.patientRepository,
                authRepository = container.authRepository,
                onOpenPatient = { patientId ->
                    navController.navigate("patient/$patientId")
                },
                onOpenReports = {
                    navController.navigate("reports")
                },
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo("patients") { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = "patient/{patientId}",
            arguments = listOf(navArgument("patientId") { type = NavType.IntType }),
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getInt("patientId") ?: return@composable
            PatientDetailScreen(
                patientId = patientId,
                patientRepository = container.patientRepository,
                reminderRepository = container.reminderRepository,
                onBack = { navController.popBackStack() },
            )
        }

        composable("reports") {
            ReportsScreen(
                reportsRepository = container.reportsRepository,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
