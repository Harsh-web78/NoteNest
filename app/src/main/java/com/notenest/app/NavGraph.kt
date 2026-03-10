package com.notenest.app

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun NavGraph(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(navController)
        }

        composable("signup") {
            SignupScreen(navController)
        }

        composable("studentHome") {
            StudentHomeScreen(navController)
        }

        composable("teacherHome") {
            TeacherHomeScreen(navController)
        }

        composable("teacherNotes") {
            StudentHomeScreen(navController)
        }

    }
}