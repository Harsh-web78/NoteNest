package com.notenest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.*
import androidx.compose.runtime.Composable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val navController = rememberNavController()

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
            }
        }
    }
}