package com.example.swasthsathi.ui.navigation

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.swasthsathi.ui.screens.*
import com.example.swasthsathi.viewmodel.AuthViewModel

@Composable
fun SwasthNavGraph() {
    val navController = rememberNavController()
    val authVm: AuthViewModel = hiltViewModel()

    val startDestination = if (authVm.isLoggedIn()) "dashboard" else "splash"

    NavHost(navController = navController, startDestination = startDestination) {

        composable("splash") {
            SplashScreen(onSplashComplete = {
                navController.navigate("login") { popUpTo("splash") { inclusive = true } }
            })
        }

        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
            })
        }

        composable("dashboard") {
            DashboardScreen(
                onNavigateToAddPatient    = { navController.navigate("add_patient") },
                onNavigateToPatientList   = { navController.navigate("patient_list") },
                onNavigateToPatientDetail = { id -> navController.navigate("patient_detail/$id") },
                onNavigateToSettings      = { navController.navigate("settings") },
                onNavigateToChatbot       = { navController.navigate("chatbot") }
            )
        }

        composable("add_patient") {
            AddPatientScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = "edit_patient/{patientId}",
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { back ->
            val patientId = back.arguments?.getString("patientId") ?: return@composable
            AddPatientScreen(
                onNavigateBack = { navController.popBackStack() },
                patientId = patientId
            )
        }

        composable("patient_list") {
            PatientListScreen(
                onNavigateBack  = { navController.popBackStack() },
                onPatientClick  = { id -> navController.navigate("patient_detail/$id") },
                onAddPatient    = { navController.navigate("add_patient") }
            )
        }

        composable(
            route = "patient_detail/{patientId}",
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { back ->
            val patientId = back.arguments?.getString("patientId") ?: return@composable
            PatientDetailScreen(
                patientId        = patientId,
                onNavigateBack   = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate("edit_patient/$id") }
            )
        }

        composable("settings") {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProfile = { navController.navigate("profile") },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("profile") {
            ProfileScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable("chatbot") {
            ChatbotScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
