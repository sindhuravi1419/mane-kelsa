package com.example.manekelsa

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.manekelsa.models.Worker
import com.example.manekelsa.services.FirestoreService
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

class AddWorkerActivity : ComponentActivity() {
    private val firestoreService = FirestoreService()
    private val storage = FirebaseStorage.getInstance()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var name by remember { mutableStateOf("") }
            var role by remember { mutableStateOf("") }
            var roleKn by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            var location by remember { mutableStateOf("") }
            var locationKn by remember { mutableStateOf("") }
            var experience by remember { mutableStateOf("") }
            var bio by remember { mutableStateOf("") }
            var bioKn by remember { mutableStateOf("") }
            var imageUri by remember { mutableStateOf<Uri?>(null) }
            var isSubmitting by remember { mutableStateOf(false) }
            var language by remember { mutableStateOf("English") }
            val scope = rememberCoroutineScope()
            val focusManager = LocalFocusManager.current

            val strings = if (language == "English") {
                mapOf(
                    "title" to "Add New Worker",
                    "name" to "Full Name",
                    "role" to "Role (English)",
                    "roleKn" to "Role (Kannada)",
                    "phone" to "Phone Number",
                    "location" to "Location (English)",
                    "locationKn" to "Location (Kannada)",
                    "exp" to "Years of Experience",
                    "bio" to "Bio (English)",
                    "bioKn" to "Bio (Kannada)",
                    "save" to "Save Worker",
                    "photo" to "Add Photo",
                    "photo_desc" to "Select profile photo",
                    "success" to "Worker Added Successfully!",
                    "back" to "Go back",
                    "switch_lang" to "Switch to Kannada"
                )
            } else {
                mapOf(
                    "title" to "ಹೊಸ ಕೆಲಸಗಾರರನ್ನು ಸೇರಿಸಿ",
                    "name" to "ಪೂರ್ಣ ಹೆಸರು",
                    "role" to "ಪಾತ್ರ (ಇಂಗ್ಲಿಷ್)",
                    "roleKn" to "ಪಾತ್ರ (ಕನ್ನಡ)",
                    "phone" to "ದೂರವಾಣಿ ಸಂಖ್ಯೆ",
                    "location" to "ಸ್ಥಳ (ಇಂಗ್ಲಿಷ್)",
                    "locationKn" to "ಸ್ಥಳ (ಕನ್ನಡ)",
                    "exp" to "ಅನುಭವದ ವರ್ಷಗಳು",
                    "bio" to "ಮಾಹಿತಿ (ಇಂಗ್ಲಿಷ್)",
                    "bioKn" to "ಮಾಹಿತಿ (ಕನ್ನಡ)",
                    "save" to "ಉಳಿಸಿ",
                    "photo" to "ಫೋಟೋ ಸೇರಿಸಿ",
                    "photo_desc" to "ಪ್ರೊಫೈಲ್ ಫೋಟೋ ಆಯ್ಕೆಮಾಡಿ",
                    "success" to "ಕೆಲಸಗಾರರನ್ನು ಯಶಸ್ವಿಯಾಗಿ ಸೇರಿಸಲಾಗಿದೆ!",
                    "back" to "ಹಿಂದಕ್ಕೆ",
                    "switch_lang" to "ಇಂಗ್ಲಿಷ್‌ಗೆ ಬದಲಾಯಿಸಿ"
                )
            }

            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? -> imageUri = uri }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(strings["title"]!!) },
                        navigationIcon = {
                            IconButton(onClick = { finish() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings["back"])
                            }
                        },
                        actions = {
                            IconButton(onClick = { language = if (language == "English") "ಕನ್ನಡ" else "English" }) {
                                Icon(Icons.Default.Language, contentDescription = null)
                            }
                        }
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { launcher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUri != null) {
                            AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null)
                        }
                    }

                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings["name"]!!) }, modifier = Modifier.fillMaxWidth())
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text(strings["role"]!!) }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = roleKn, onValueChange = { roleKn = it }, label = { Text(strings["roleKn"]!!) }, modifier = Modifier.weight(1f))
                    }

                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(strings["phone"]!!) }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text(strings["location"]!!) }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = locationKn, onValueChange = { locationKn = it }, label = { Text(strings["locationKn"]!!) }, modifier = Modifier.weight(1f))
                    }

                    OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text(strings["exp"]!!) }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text(strings["bio"]!!) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(value = bioKn, onValueChange = { bioKn = it }, label = { Text(strings["bioKn"]!!) }, modifier = Modifier.fillMaxWidth(), minLines = 2)

                    Button(
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        enabled = !isSubmitting && name.isNotBlank() && phone.isNotBlank(),
                        onClick = {
                            isSubmitting = true
                            scope.launch {
                                try {
                                    var downloadUrl = ""
                                    imageUri?.let { uri ->
                                        val fileName = "workers/${UUID.randomUUID()}.jpg"
                                        val ref = storage.reference.child(fileName)
                                        ref.putFile(uri).await()
                                        downloadUrl = ref.downloadUrl.await().toString()
                                    }

                                    val newWorker = Worker(
                                        name = name,
                                        role = role,
                                        roleKn = roleKn,
                                        phone = phone,
                                        location = location,
                                        locationKn = locationKn,
                                        experience = experience.toIntOrNull() ?: 0,
                                        bio = bio,
                                        bioKn = bioKn,
                                        photoURL = downloadUrl
                                    )
                                    firestoreService.addWorker(newWorker)
                                    Toast.makeText(this@AddWorkerActivity, strings["success"]!!, Toast.LENGTH_SHORT).show()
                                    finish()
                                } catch (e: Exception) {
                                    Toast.makeText(this@AddWorkerActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                    isSubmitting = false
                                }
                            }
                        }
                    ) {
                        if (isSubmitting) CircularProgressIndicator(color = Color.White) else Text(strings["save"]!!)
                    }
                }
            }
        }
    }
}
