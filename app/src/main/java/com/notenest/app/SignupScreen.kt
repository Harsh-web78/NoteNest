package com.notenest.app

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SignupScreen(navController: NavController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF134E5E), Color(0xFF71B280))
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(10.dp)
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Text(
                    text = "Create Account",
                    fontSize = 24.sp
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it.trim() },
                    label = { Text("Password (min 6 char)") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {

                        if (name.isBlank() || email.isBlank() || password.length < 6) {
                            Toast.makeText(context, "Enter valid details", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        loading = true

                        auth.createUserWithEmailAndPassword(email, password)
                            .addOnSuccessListener {

                                val uid = auth.currentUser!!.uid

                                val userData = hashMapOf(
                                    "name" to name,
                                    "email" to email,
                                    "role" to "student"
                                )

                                db.collection("users").document(uid).set(userData)
                                    .addOnSuccessListener {
                                        loading = false
                                        Toast.makeText(context, "Account Created", Toast.LENGTH_SHORT).show()
                                        navController.navigate("login")
                                    }
                            }
                            .addOnFailureListener {
                                loading = false
                                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                            }

                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (loading)
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    else
                        Text("Signup")
                }
            }
        }
    }
}