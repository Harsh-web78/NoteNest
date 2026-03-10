package com.notenest.app

import android.widget.Toast
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(navController: NavController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var role by remember { mutableStateOf("Student") }
    var expanded by remember { mutableStateOf(false) }

    var loading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition()

    val color1 by infiniteTransition.animateColor(
        initialValue = Color(0xFF1E3A8A),
        targetValue = Color(0xFF2563EB),
        animationSpec = infiniteRepeatable(
            animation = tween(3000),
            repeatMode = RepeatMode.Reverse
        )
    )

    val color2 by infiniteTransition.animateColor(
        initialValue = Color(0xFF3B82F6),
        targetValue = Color(0xFF60A5FA),
        animationSpec = infiniteRepeatable(
            animation = tween(3000),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(color1, color2))
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "NoteNest",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {

                Column(
                    modifier = Modifier.padding(26.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    Text(
                        "Welcome Back",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),

                        visualTransformation =
                            if (passwordVisible)
                                VisualTransformation.None
                            else
                                PasswordVisualTransformation(),

                        trailingIcon = {

                            Row {

                                IconButton(
                                    onClick = {
                                        passwordVisible = !passwordVisible
                                    }
                                ) {

                                    Icon(
                                        if (passwordVisible)
                                            Icons.Default.VisibilityOff
                                        else
                                            Icons.Default.Visibility,
                                        contentDescription = null
                                    )

                                }

                            }

                        }
                    )

                    // FIXED DROPDOWN
                    Box {

                        OutlinedTextField(
                            value = role,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Login As") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = true },

                            trailingIcon = {

                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    modifier = Modifier.clickable {
                                        expanded = true
                                    }
                                )

                            }
                        )

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {

                            listOf("Student", "Teacher").forEach {

                                DropdownMenuItem(
                                    text = { Text(it) },
                                    onClick = {
                                        role = it
                                        expanded = false
                                    }
                                )

                            }

                        }

                    }

                    Button(
                        onClick = {

                            if (email.isBlank() || password.isBlank()) {

                                Toast.makeText(
                                    context,
                                    "Enter email & password",
                                    Toast.LENGTH_SHORT
                                ).show()

                                return@Button
                            }

                            loading = true

                            auth.signInWithEmailAndPassword(email, password)
                                .addOnSuccessListener {

                                    loading = false

                                    if (role == "Student") {

                                        navController.navigate("studentHome") {
                                            popUpTo("login") { inclusive = true }
                                        }

                                    } else {

                                        navController.navigate("teacherHome") {
                                            popUpTo("login") { inclusive = true }
                                        }

                                    }

                                }
                                .addOnFailureListener {

                                    loading = false

                                    Toast.makeText(
                                        context,
                                        it.message,
                                        Toast.LENGTH_LONG
                                    ).show()

                                }

                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {

                        if (loading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )

                        } else {

                            Text("Login")

                        }

                    }

                    TextButton(
                        onClick = {
                            navController.navigate("signup")
                        }
                    ) {
                        Text("Create new account")
                    }

                }
            }
        }
    }
}