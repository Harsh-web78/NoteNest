package com.notenest.app

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherHomeScreen(navController: NavController) {

    val context = LocalContext.current
    val storage = FirebaseStorage.getInstance()
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Java") }
    var expanded by remember { mutableStateOf(false) }
    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var loading by remember { mutableStateOf(false) }

    val subjects = listOf(
        "Java",
        "Python",
        "Networking Essential",
        "C Programming",
        "C++",
        "Data Science"
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        pdfUri = uri
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {

            // 🔙 BACK BUTTON
            IconButton(
                onClick = {
                    navController.navigate("login") {
                        popUpTo(0)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Upload Study Material",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(14.dp)
            ) {

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    // TITLE
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("PDF Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // SUBJECT DROPDOWN
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {

                        OutlinedTextField(
                            value = subject,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Subject") },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            subjects.forEach {
                                DropdownMenuItem(
                                    text = { Text(it) },
                                    onClick = {
                                        subject = it
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    // SELECT PDF
                    Button(
                        onClick = {
                            launcher.launch("application/pdf")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (pdfUri == null) "Select PDF" else "PDF Selected ✅")
                    }

                    // UPLOAD BUTTON
                    Button(
                        onClick = {

                            if (pdfUri == null || title.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Enter title & select PDF",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }

                            loading = true

                            val fileName = UUID.randomUUID().toString()
                            val ref = storage.reference.child("notes/$fileName.pdf")

                            ref.putFile(pdfUri!!)
                                .continueWithTask { task ->
                                    if (!task.isSuccessful) {
                                        throw task.exception!!
                                    }
                                    ref.downloadUrl
                                }
                                .addOnSuccessListener { downloadUri ->

                                    val note = hashMapOf(
                                        "title" to title,
                                        "subject" to subject,
                                        "pdfUrl" to downloadUri.toString(),
                                        "uploadedBy" to auth.currentUser!!.uid,
                                        "timestamp" to System.currentTimeMillis()
                                    )

                                    db.collection("notes")
                                        .add(note)
                                        .addOnSuccessListener {

                                            loading = false
                                            title = ""
                                            pdfUri = null

                                            Toast.makeText(
                                                context,
                                                "Upload Successful 🎉",
                                                Toast.LENGTH_SHORT
                                            ).show()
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
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text("Upload PDF")
                        }
                    }

                    // 👇 VIEW UPLOADED PDFs
                    Button(
                        onClick = {
                            navController.navigate("studentHome")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit PDF")
                    }
                }
            }
        }
    }
}