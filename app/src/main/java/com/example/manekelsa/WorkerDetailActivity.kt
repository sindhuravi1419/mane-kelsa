package com.example.manekelsa

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.manekelsa.models.Worker

class WorkerDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val worker = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("WORKER_DATA", Worker::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("WORKER_DATA") as? Worker
        }

        setContent {
            if (worker != null) {
                DetailScreen(worker, onBack = { finish() }, onCall = { dialNumber(worker.phone) })
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("Error: Worker data missing", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }

    private fun dialNumber(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
        startActivity(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(worker: Worker, onBack: () -> Unit, onCall: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Worker Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to list")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                worker.name, 
                style = MaterialTheme.typography.headlineMedium, 
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { contentDescription = "Worker Name: ${worker.name}" }
            )
            Text(
                worker.role, 
                style = MaterialTheme.typography.titleLarge, 
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { contentDescription = "Role: ${worker.role}" }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            InfoRow("Experience", "${worker.experience} Years")
            InfoRow("Location", worker.location)
            InfoRow("Rating", "⭐ ${worker.rating}")
            InfoRow("Status", if (worker.isAvailable) "Available Now" else "Currently Busy")

            if (worker.bio.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Bio", fontSize = 14.sp, color = Color.Gray)
                Text(worker.bio, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onCall,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .semantics { contentDescription = "Call ${worker.name} at ${worker.phone}" }
            ) {
                Icon(Icons.Default.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Call ${worker.name}", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$label: $value"
            }
    ) {
        Text(label, fontSize = 14.sp, color = Color.Gray)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}
