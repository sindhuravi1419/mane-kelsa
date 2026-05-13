package com.example.manekelsa

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.manekelsa.models.Worker
import com.example.manekelsa.services.FirestoreService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException

class WorkerListActivity : ComponentActivity() {
    private val firestoreService = FirestoreService()
    private val auth = FirebaseAuth.getInstance()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var allWorkers by remember { mutableStateOf<List<Worker>>(emptyList()) }
            var searchQuery by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(true) }
            var otherError by remember { mutableStateOf<String?>(null) }
            var language by remember { mutableStateOf("English") }
            var retryTrigger by remember { mutableIntStateOf(0) }

            val strings = if (language == "English") {
                mapOf("title" to "Worker Directory", "search" to "Search workers...", "admin" to "Admin Tools", "logout" to "Logout")
            } else {
                mapOf("title" to "ಕೆಲಸಗಾರರ ಪಟ್ಟಿ", "search" to "ಹುಡುಕಿ...", "admin" to "ನಿರ್ವಾಹಕ ಪರಿಕರಗಳು", "logout" to "ಲಾಗ್ ಔಟ್")
            }

            LaunchedEffect(retryTrigger) {
                isLoading = true
                otherError = null
                try {
                    allWorkers = firestoreService.getAllWorkers()
                } catch (e: Exception) {
                    otherError = e.localizedMessage
                } finally {
                    isLoading = false
                }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(strings["title"]!!) },
                        actions = {
                            IconButton(onClick = {
                                startActivity(Intent(this@WorkerListActivity, MainActivity::class.java))
                            }) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = strings["admin"], tint = MaterialTheme.colorScheme.primary)
                            }
                            
                            IconButton(onClick = { language = if (language == "English") "KN" else "English" }) {
                                Icon(Icons.Default.Language, contentDescription = null)
                            }
                            
                            IconButton(onClick = {
                                auth.signOut()
                                startActivity(Intent(this@WorkerListActivity, LoginActivity::class.java))
                                finish()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = strings["logout"])
                            }
                        }
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(onClick = {
                        startActivity(Intent(this@WorkerListActivity, AddWorkerActivity::class.java))
                    }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                    }
                }
            ) { padding ->
                Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(strings["search"]!!) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    } else if (otherError != null) {
                        Text("Error: $otherError", color = Color.Red)
                        Button(onClick = { retryTrigger++ }) { Text("Retry") }
                    } else {
                        val filtered = allWorkers.filter { 
                            it.name.contains(searchQuery, true) || 
                            it.role.contains(searchQuery, true) || 
                            it.roleKn.contains(searchQuery, true) ||
                            it.location.contains(searchQuery, true) ||
                            it.locationKn.contains(searchQuery, true)
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filtered) { worker ->
                                WorkerCard(worker, language) {
                                    val intent = Intent(this@WorkerListActivity, WorkerDetailActivity::class.java)
                                    intent.putExtra("WORKER_DATA", worker)
                                    intent.putExtra("LANGUAGE", language)
                                    startActivity(intent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkerCard(worker: Worker, language: String, onClick: () -> Unit) {
    val displayRole = if (language == "English" || worker.roleKn.isEmpty()) worker.role else worker.roleKn
    val displayLocation = if (language == "English" || worker.locationKn.isEmpty()) worker.location else worker.locationKn
    val expSuffix = if (language == "English") "yrs" else "ವರ್ಷ"

    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(worker.name, style = MaterialTheme.typography.titleLarge)
            Text("$displayRole • ${worker.experience} $expSuffix", color = MaterialTheme.colorScheme.secondary)
            Text("📍 $displayLocation")
        }
    }
}
