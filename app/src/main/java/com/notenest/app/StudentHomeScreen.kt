package com.notenest.app

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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

data class Note(
    val id: String = "",
    val title: String = "",
    val subject: String = "",
    val pdfUrl: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(navController: NavController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    var isTeacher by remember { mutableStateOf(false) }

    var editDialog by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf("") }
    var editSubject by remember { mutableStateOf("") }
    var editId by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {

        if (navController.previousBackStackEntry?.destination?.route == "teacherHome") {
            isTeacher = true
        }

        db.collection("notes")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener {

                notes = it.documents.map { doc ->
                    Note(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        subject = doc.getString("subject") ?: "",
                        pdfUrl = doc.getString("pdfUrl") ?: ""
                    )
                }

                loading = false
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141E30), Color(0xFF243B55))
                )
            )
    ) {

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {

                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),

                    title = { Text("Notes", color = Color.White) },

                    navigationIcon = {

                        IconButton(onClick = {

                            if (isTeacher) {

                                navController.navigate("teacherHome") {
                                    popUpTo("studentHome") { inclusive = true }
                                }

                            } else {

                                navController.navigate("login") {
                                    popUpTo("studentHome") { inclusive = true }
                                }

                            }

                        }) {

                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }

                    },

                    actions = {

                        IconButton(onClick = {

                            auth.signOut()

                            navController.navigate("login") {
                                popUpTo(0)
                            }

                        }) {

                            Icon(
                                Icons.Default.ExitToApp,
                                contentDescription = null,
                                tint = Color.White
                            )

                        }

                    }

                )

            }

        ) { padding ->

            if (loading) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(color = Color.White)

                }

            } else {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    items(notes) { note ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF1F2A40)
                            )
                        ) {

                            Row(
                                modifier = Modifier
                                    .padding(18.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = Color.Red,
                                    modifier = Modifier.size(36.dp)
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        note.title,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )

                                    Text(
                                        note.subject,
                                        color = Color.LightGray
                                    )

                                }

                                // OPEN PDF
                                IconButton(onClick = {

                                    val intent = Intent(Intent.ACTION_VIEW)
                                    intent.data = Uri.parse(note.pdfUrl)
                                    context.startActivity(intent)

                                }) {

                                    Icon(
                                        Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = Color.White
                                    )

                                }

                                // DOWNLOAD PDF
                                IconButton(onClick = {

                                    val request =
                                        DownloadManager.Request(Uri.parse(note.pdfUrl))

                                    request.setTitle(note.title)
                                    request.setDescription("Downloading PDF...")
                                    request.setNotificationVisibility(
                                        DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                    )

                                    request.setDestinationInExternalPublicDir(
                                        Environment.DIRECTORY_DOWNLOADS,
                                        "${note.title}.pdf"
                                    )

                                    val manager =
                                        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

                                    manager.enqueue(request)

                                    Toast.makeText(
                                        context,
                                        "Downloading...",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                }) {

                                    Icon(
                                        Icons.Default.Download,
                                        contentDescription = null,
                                        tint = Color.Cyan
                                    )

                                }

                                // TEACHER CONTROLS
                                if (isTeacher) {

                                    IconButton(onClick = {

                                        editDialog = true
                                        editTitle = note.title
                                        editSubject = note.subject
                                        editId = note.id

                                    }) {

                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = Color.Green
                                        )

                                    }

                                    IconButton(onClick = {

                                        db.collection("notes")
                                            .document(note.id)
                                            .delete()

                                        notes = notes.filter {
                                            it.id != note.id
                                        }

                                        Toast.makeText(
                                            context,
                                            "Deleted",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                    }) {

                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = Color.Red
                                        )

                                    }

                                }

                            }

                        }

                    }

                }

            }

        }

        if (editDialog) {

            AlertDialog(

                onDismissRequest = { editDialog = false },

                confirmButton = {

                    Button(onClick = {

                        db.collection("notes")
                            .document(editId)
                            .update(
                                mapOf(
                                    "title" to editTitle,
                                    "subject" to editSubject
                                )
                            )

                        editDialog = false

                        Toast.makeText(
                            context,
                            "Updated",
                            Toast.LENGTH_SHORT
                        ).show()

                    }) {

                        Text("Update")

                    }

                },

                dismissButton = {

                    Button(onClick = { editDialog = false }) {
                        Text("Cancel")
                    }

                },

                title = { Text("Edit Note") },

                text = {

                    Column {

                        OutlinedTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            label = { Text("Title") }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = editSubject,
                            onValueChange = { editSubject = it },
                            label = { Text("Subject") }
                        )

                    }

                }

            )

        }

    }

}