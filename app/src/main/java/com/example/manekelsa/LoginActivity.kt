package com.example.manekelsa

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : ComponentActivity() {
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (auth.currentUser != null) {
            navigateToMain()
        }

        setContent {
            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(false) }
            var isEmailModeVisible by remember { mutableStateOf(false) }
            var language by remember { mutableStateOf("English") }
            val focusManager = LocalFocusManager.current

            val strings = if (language == "English") {
                mapOf(
                    "title" to "Mane-Kelsa",
                    "subtitle" to "Find the right hands for your work",
                    "guest" to "Get Started (Guest Login)",
                    "guest_desc" to "Enter the app as a guest to browse workers",
                    "email_login" to "Sign in as Admin",
                    "email_hint" to "Admin Email",
                    "password_hint" to "Password",
                    "login_btn" to "Login as Admin",
                    "back" to "Back to Home",
                    "admin_note" to "Admin access is restricted to authorized personnel only.",
                    "fill_fields" to "Please fill all fields",
                    "switch_lang" to "Switch to Kannada"
                )
            } else {
                mapOf(
                    "title" to "ಮನೆ-ಕೆಲಸ",
                    "subtitle" to "ನಿಮ್ಮ ಕೆಲಸಕ್ಕೆ ಸರಿಯಾದ ವ್ಯಕ್ತಿಗಳನ್ನು ಹುಡುಕಿ",
                    "guest" to "ಪ್ರಾರಂಭಿಸಿ (ಅತಿಥಿ ಲಾಗಿನ್)",
                    "guest_desc" to "ಕೆಲಸಗಾರರನ್ನು ನೋಡಲು ಅತಿಥಿಯಾಗಿ ಪ್ರವೇಶಿಸಿ",
                    "email_login" to "ನಿರ್ವಾಹಕರಾಗಿ ಸೈನ್ ಇನ್ ಮಾಡಿ",
                    "email_hint" to "ನಿರ್ವಾಹಕರ ಇಮೇಲ್",
                    "password_hint" to "ಪಾಸ್‌ವರ್ಡ್",
                    "login_btn" to "ನಿರ್ವಾಹಕರಾಗಿ ಲಾಗಿನ್ ಮಾಡಿ",
                    "back" to "ಹಿಂದಕ್ಕೆ",
                    "admin_note" to "ನಿರ್ವಾಹಕ ಪ್ರವೇಶವನ್ನು ಅಧಿಕೃತ ವ್ಯಕ್ತಿಗಳಿಗೆ ಮಾತ್ರ ಸೀಮಿತಗೊಳಿಸಲಾಗಿದೆ.",
                    "fill_fields" to "ದಯವಿಟ್ಟು ಎಲ್ಲಾ ಕ್ಷೇತ್ರಗಳನ್ನು ಭರ್ತಿ ಮಾಡಿ",
                    "switch_lang" to "ಇಂಗ್ಲಿಷ್‌ಗೆ ಬದಲಾಯಿಸಿ"
                )
            }

            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(modifier = Modifier.fillMaxSize()) {
                    IconButton(
                        onClick = { language = if (language == "English") "ಕನ್ನಡ" else "English" },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .semantics { contentDescription = strings["switch_lang"]!! }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null)
                            Text(if (language == "English") " KN" else " EN", fontSize = 12.sp)
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            strings["title"]!!, 
                            style = MaterialTheme.typography.displaySmall, 
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            strings["subtitle"]!!, 
                            fontSize = 16.sp, 
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(bottom = 48.dp)
                        )

                        if (isLoading) {
                            CircularProgressIndicator()
                        } else if (!isEmailModeVisible) {
                            // Primary Action: Guest Login (Accessible to everyone)
                            Button(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .semantics { 
                                        role = Role.Button
                                        contentDescription = strings["guest_desc"]!! 
                                    },
                                onClick = {
                                    isLoading = true
                                    // Bypass restriction: Enter app even if Firebase anonymous login fails
                                    auth.signInAnonymously().addOnCompleteListener { task ->
                                        if (!task.isSuccessful) {
                                            Toast.makeText(this@LoginActivity, "Entering in Guest Mode (Offline/Demo)", Toast.LENGTH_SHORT).show()
                                        }
                                        navigateToMain()
                                    }
                                }
                            ) {
                                Text(strings["guest"]!!, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Secondary Action: Admin Login (Restricted)
                            TextButton(
                                onClick = { isEmailModeVisible = true },
                                modifier = Modifier.semantics { 
                                    role = Role.Button 
                                }
                            ) {
                                Text(strings["email_login"]!!, color = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            // Restricted Admin Login Form
                            Text(
                                strings["admin_note"]!!, 
                                fontSize = 13.sp, 
                                color = MaterialTheme.colorScheme.error, 
                                modifier = Modifier.padding(bottom = 16.dp),
                                fontWeight = FontWeight.SemiBold
                            )
                            
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(strings["email_hint"]!!) },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(strings["password_hint"]!!) },
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Button(
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                onClick = {
                                    if (email.isBlank() || password.isBlank()) {
                                        Toast.makeText(this@LoginActivity, strings["fill_fields"]!!, Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    isLoading = true
                                    auth.signInWithEmailAndPassword(email, password)
                                        .addOnCompleteListener { result ->
                                            if (result.isSuccessful) {
                                                navigateToMain()
                                            } else {
                                                isLoading = false
                                                Toast.makeText(this@LoginActivity, "Access Denied: ${result.exception?.message}", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                }
                            ) {
                                Text(strings["login_btn"]!!)
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))

                            TextButton(
                                onClick = { isEmailModeVisible = false },
                                modifier = Modifier.semantics { role = Role.Button }
                            ) {
                                Text(strings["back"]!!)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, WorkerListActivity::class.java))
        finish()
    }
}
