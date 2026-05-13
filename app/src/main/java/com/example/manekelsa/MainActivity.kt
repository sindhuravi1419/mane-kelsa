package com.example.manekelsa

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.manekelsa.models.Worker
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val projectId = FirebaseApp.getInstance().options.projectId

        setContent {
            var isLoading by remember { mutableStateOf(false) }
            var statusMessage by remember { mutableStateOf<String?>(null) }
            var isError by remember { mutableStateOf(false) }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Mane-Kelsa Admin", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("Database Wipe & Reload (Bilingual Data)", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Project: $projectId", fontSize = 12.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(32.dp))

                    if (isLoading) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(statusMessage ?: "Processing...", textAlign = TextAlign.Center)
                    } else {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                            modifier = Modifier.fillMaxWidth().height(64.dp),
                            onClick = {
                                isLoading = true
                                isError = false
                                statusMessage = "Starting Reset..."
                                lifecycleScope.launch {
                                    try {
                                        val db = FirebaseFirestore.getInstance()
                                        val collection = db.collection("workers")
                                        
                                        // 1. DELETE ALL OLD DATA
                                        statusMessage = "Clearing existing records..."
                                        val snapshot = collection.get().await()
                                        if (!snapshot.isEmpty) {
                                            val deleteBatch = db.batch()
                                            snapshot.documents.forEach { deleteBatch.delete(it.reference) }
                                            deleteBatch.commit().await()
                                        }

                                        // 2. UPLOAD 100 NEW RECORDS
                                        val workers = getSampleWorkers()
                                        statusMessage = "Uploading ${workers.size} fresh workers..."
                                        
                                        val writeBatch = db.batch()
                                        workers.forEach { worker ->
                                            val docRef = collection.document(worker.id)
                                            writeBatch.set(docRef, worker)
                                        }
                                        writeBatch.commit().await()
                                        
                                        statusMessage = "Database Updated Successfully!"
                                        Toast.makeText(this@MainActivity, "100 Bilingual Workers Synced!", Toast.LENGTH_SHORT).show()
                                        
                                        startActivity(Intent(this@MainActivity, WorkerListActivity::class.java))
                                    } catch (e: Exception) {
                                        isError = true
                                        statusMessage = if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                                            "FAILED: Permission Denied. Check your Firebase Rules."
                                        } else {
                                            "ERROR: ${e.localizedMessage}"
                                        }
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        ) {
                            Text("WIPE & RELOAD 100 BILINGUAL WORKERS", textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                startActivity(Intent(this@MainActivity, WorkerListActivity::class.java))
                            }
                        ) {
                            Text("Go to Worker List")
                        }
                    }

                    if (statusMessage != null) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isError) Color(0xFFFFEBEE) else Color(0xFFE8F5E9))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = statusMessage!!,
                                color = if (isError) Color.Red else Color(0xFF2E7D32),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    private fun getSampleWorkers(): List<Worker> {
        return listOf(
            Worker("worker1", "Charles Frey", "5430233580", "Plumber", "ಪ್ಲಂಬರ್", 14, 4.5, "Douglastown", "ಡೌಗ್ಲಾಸ್‌ಟೌನ್", true),
            Worker("worker2", "Sharon Martinez", "3398619189", "Carpenter", "ಕಾರ್ಪೆಂಟರ್", 3, 4.8, "Annbury", "ಆನ್ಬರಿ", true),
            Worker("worker3", "Matthew Weeks", "4503692784", "Painter", "ಪೇಂಟರ್", 5, 4.2, "North Julianside", "ನಾರ್ತ್ ಜೂಲಿಯನ್ ಸೈಡ್", true),
            Worker("worker4", "Ravi Kumar", "9876543210", "Electrician", "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್", 8, 4.6, "Bengaluru", "ಬೆಂಗಳೂರು", true),
            Worker("worker5", "Suma Hegde", "9988776655", "Tailor", "ಟೈಲರ್", 12, 4.9, "Mysuru", "ಮೈಸೂರು", true),
            Worker("worker6", "Lokesh B.", "8877665544", "Mason", "ಮೇಸ್ತ್ರಿ", 6, 4.0, "Hubballi", "ಹುಬ್ಬಳ್ಳಿ", true),
            Worker("worker7", "Anita Rao", "7766554433", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 4, 4.5, "Mangaluru", "ಮಂಗಳೂರು", true),
            Worker("worker8", "Prakash J.", "6655443322", "Driver", "ಚಾಲಕ", 10, 4.7, "Dharwad", "ಧಾರವಾಡ", true),
            Worker("worker9", "Meena K.", "5544332211", "Gardener", "ತೋಟಗಾರ", 5, 4.3, "Chikkamagaluru", "ಚಿಕ್ಕಮಗಳೂರು", true),
            Worker("worker10", "Suresh Raina", "4433221100", "Plumber", "ಪ್ಲಂಬರ್", 7, 3.9, "Belagavi", "ಬೆಳಗಾವಿ", true),
            Worker("worker11", "Deepa M.", "3322110099", "Cook", "ಅಡುಗೆಯವರು", 15, 4.9, "Udupi", "ಉಡುಪಿ", true),
            Worker("worker12", "Vikram Singh", "2211009988", "Security Guard", "ಭದ್ರತಾ ಸಿಬ್ಬಂದಿ", 9, 4.1, "Kalaburagi", "ಕಲಬುರಗಿ", true),
            Worker("worker13", "Kavita S.", "9911223344", "Babysitter", "ಶಿಶುಪಾಲಕರು", 3, 4.6, "Shivamogga", "ಶಿವಮೊಗ್ಗ", true),
            Worker("worker14", "Manjunath P.", "8822334455", "Mechanic", "ಮೆಕ್ಯಾನಿಕ್", 11, 4.4, "Tumakuru", "ತುಮಕೂರು", true),
            Worker("worker15", "Radha K.", "7733445566", "Yoga Instructor", "ಯೋಗ ತರಬೇತುದಾರರು", 6, 5.0, "Bengaluru", "ಬೆಂಗಳೂರು", true),
            Worker("worker16", "Gopal V.", "6644556677", "Watchman", "ವಾಚ್‌ಮನ್", 20, 4.2, "Hassan", "ಹಾಸನ", true),
            Worker("worker17", "Sneha Patil", "5555667788", "Beautician", "ಬ್ಯೂಟಿಷಿಯನ್", 5, 4.8, "Bagalkote", "ಬಾಗಲಕೋಟೆ", true),
            Worker("worker18", "Rajesh M.", "4466778899", "AC Tech", "ಎಸಿ ತಂತ್ರಜ್ಞ", 7, 4.3, "Ballari", "ಬಳ್ಳಾರಿ", true),
            Worker("worker19", "Vijay Lakshmi", "3377889900", "Laundress", "ಬಟ್ಟೆ ಒಗೆಯುವವರು", 8, 4.5, "Kolar", "ಕೋಲಾರ", true),
            Worker("worker20", "Abdul Khan", "2288990011", "Welder", "ವೆಲ್ಡರ್", 13, 4.6, "Vijayapura", "ವಿಜಯಪುರ", true),
            Worker("worker21", "Sunita Sharma", "1122334455", "Chef", "ಶೆಫ್", 10, 4.9, "Mandya", "ಮಂಡ್ಯ", true),
            Worker("worker22", "Kiran Gowda", "2233445566", "Pest Control", "ಕೀಟ ನಿಯಂತ್ರಣ", 4, 4.1, "Kodagu", "ಕೊಡಗು", true),
            Worker("worker23", "Naveen Raj", "3344556677", "Car Washer", "ಕಾರ್ ವಾಷರ್", 2, 4.0, "Gadag", "ಗದಗ್", true),
            Worker("worker24", "Priyanka M.", "4455667788", "Nurse", "ನರ್ಸ್", 12, 4.8, "Bidar", "ಬೀದರ್", true),
            Worker("worker25", "Sandeep K.", "5566778899", "Carpenter", "ಕಾರ್ಪೆಂಟರ್", 9, 4.5, "Koppal", "ಕೊಪ್ಪಳ", true),
            Worker("worker26", "Arun Kumar", "9900112233", "IT Support", "ಐಟಿ ಸಪೋರ್ಟ್", 6, 4.4, "Mysuru", "ಮೈಸೂರು", true),
            Worker("worker27", "Deepak S.", "8811223344", "Photographer", "ಫೋಟೋಗ್ರಾಫರ್", 4, 4.7, "Bengaluru", "ಬೆಂಗಳೂರು", true),
            Worker("worker28", "Megha Rao", "7722334455", "Tutor", "ಬೋಧಕರು", 3, 4.9, "Dharwad", "ಧಾರವಾಡ", true),
            Worker("worker29", "Santhosh J.", "6633445566", "Delivery Partner", "ಡೆಲಿವರಿ ಪಾಲುದಾರ", 2, 4.2, "Mangaluru", "ಮಂಗಳೂರು", true),
            Worker("worker30", "Roopa M.", "5544556677", "Pet Groomer", "ಸಾಕುಪ್ರಾಣಿಗಳ ಅಂದಗೊಳಿಸುವವರು", 5, 4.6, "Udupi", "ಉಡುಪಿ", true),
            Worker("worker31", "Chethan K.", "4455667788", "Painter", "ಪೇಂಟರ್", 12, 4.3, "Belagavi", "ಬೆಳಗಾವಿ", true),
            Worker("worker32", "Shashi K.", "3366778899", "Electrician", "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್", 15, 4.8, "Kalaburagi", "ಕಲಬುರಗಿ", true),
            Worker("worker33", "Bharath G.", "2277889900", "Plumber", "ಪ್ಲಂಬರ್", 8, 4.1, "Shivamogga", "ಶಿವಮೊಗ್ಗ", true),
            Worker("worker34", "Lakshmi N.", "1188990011", "Cook", "ಅಡುಗೆಯವರು", 20, 5.0, "Tumakuru", "ತುಮಕೂರು", true),
            Worker("worker35", "Pawan H.", "9999001122", "Security", "ಭದ್ರತಾ ಸಿಬ್ಬಂದಿ", 10, 4.4, "Hassan", "ಹಾಸನ", true),
            Worker("worker36", "Sindhu V.", "8888112233", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 7, 4.5, "Bagalkote", "ಬಾಗಲಕೋಟೆ", true),
            Worker("worker37", "Harish P.", "7777223344", "Mechanic", "ಮೆಕ್ಯಾನಿಕ್", 9, 4.7, "Ballari", "ಬಳ್ಳಾರಿ", true),
            Worker("worker38", "Divya R.", "6666334455", "Beautician", "ಬ್ಯೂಟಿಷಿಯನ್", 4, 4.9, "Kolar", "ಕೋಲಾರ", true),
            Worker("worker39", "Ramesh T.", "5555445566", "AC Technician", "ಎಸಿ ತಂತ್ರಜ್ಞ", 6, 4.2, "Vijayapura", "ವಿಜಯಪುರ", true),
            Worker("worker40", "Savitha D.", "4444556677", "Yoga Instructor", "ಯೋಗ ತರಬೇತುದಾರರು", 11, 4.8, "Mandya", "ಮಂಡ್ಯ", true),
            Worker("worker41", "Mohammed Ali", "9912345678", "Welder", "ವೆಲ್ಡರ್", 14, 4.5, "Raichur", "ರಾಯಚೂರು", true),
            Worker("worker42", "Basavaraj S.", "9812345679", "Mason", "ಮೇಸ್ತ್ರಿ", 5, 4.0, "Yadgir", "ಯಾದಗಿರಿ", true),
            Worker("worker43", "Yashwanth G.", "9712345680", "Carpenter", "ಕಾರ್ಪೆಂಟರ್", 7, 4.2, "Gadag", "ಗದಗ್", true),
            Worker("worker44", "Mallikarjun P.", "9612345681", "Driver", "ಚಾಲಕ", 10, 4.6, "Haveri", "ಹಾವೇರಿ", true),
            Worker("worker45", "Srinivas K.", "9512345682", "Plumber", "ಪ್ಲಂಬರ್", 8, 4.3, "Koppal", "ಕೊಪ್ಪಳ", true),
            Worker("worker46", "Renuka M.", "9412345683", "Tailor", "ಟೈಲರ್", 6, 4.7, "Chamarajanagar", "ಚಾಮರಾಜನಗರ", true),
            Worker("worker47", "Girish H.", "9312345684", "Electrician", "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್", 9, 4.4, "Ramanagara", "ರಾಮನಗರ", true),
            Worker("worker48", "Pooja Hegde", "9212345685", "Painter", "ಪೇಂಟರ್", 4, 4.1, "Chikkaballapur", "ಚಿಕ್ಕಬಳ್ಳಾಪುರ", true),
            Worker("worker49", "Tejas V.", "9112345686", "Mason", "ಮೇಸ್ತ್ರಿ", 11, 4.5, "Chitradurga", "ಚಿತ್ರದುರ್ಗ", true),
            Worker("worker50", "Vinayaka S.", "9012345687", "Carpenter", "ಕಾರ್ಪೆಂಟರ್", 13, 4.8, "Davanagere", "ದಾವಣಗೆರೆ", true),
            Worker("worker51", "Anand R.", "8912345688", "Security", "ಭದ್ರತಾ ಸಿಬ್ಬಂದಿ", 15, 4.3, "Bengaluru", "ಬೆಂಗಳೂರು", true),
            Worker("worker52", "Saraswathi K.", "8812345689", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 12, 4.9, "Mysuru", "ಮೈಸೂರು", true),
            Worker("worker53", "Raghavendra M.", "8712345690", "Cook", "ಅಡುಗೆಯವರು", 20, 4.8, "Hubballi", "ಹುಬ್ಬಳ್ಳಿ", true),
            Worker("worker54", "Shanthala P.", "8612345691", "Tailor", "ಟೈಲರ್", 5, 4.4, "Mangaluru", "ಮಂಗಳೂರು", true),
            Worker("worker55", "Manjunath G.", "8512345692", "Mechanic", "ಮೆಕ್ಯಾನಿಕ್", 10, 4.6, "Dharwad", "ಧಾರವಾಡ", true),
            Worker("worker56", "Bhagya S.", "8412345693", "Babysitter", "ಶಿಶುಪಾಲಕರು", 3, 4.7, "Udupi", "ಉಡುಪಿ", true),
            Worker("worker57", "Shankar L.", "8312345694", "Mason", "ಮೇಸ್ತ್ರಿ", 8, 4.2, "Belagavi", "ಬೆಳಗಾವಿ", true),
            Worker("worker58", "Nirmala B.", "8212345695", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 6, 4.5, "Kalaburagi", "ಕಲಬುರಗಿ", true),
            Worker("worker59", "Karthik V.", "8112345696", "Electrician", "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್", 7, 4.3, "Shivamogga", "ಶಿವಮೊಗ್ಗ", true),
            Worker("worker60", "Anitha D.", "8012345697", "Yoga Instructor", "ಯೋಗ ತರಬೇತುದಾರರು", 4, 5.0, "Tumakuru", "ತುಮಕೂರು", true),
            Worker("worker61", "Prabhu K.", "7912345698", "Plumber", "ಪ್ಲಂಬರ್", 11, 4.1, "Hassan", "ಹಾಸನ", true),
            Worker("worker62", "Lakshmamma", "7812345699", "Gardener", "ತೋಟಗಾರ", 15, 4.6, "Chikkamagaluru", "ಚಿಕ್ಕಮಗಳೂರು", true),
            Worker("worker63", "Basava J.", "7712345700", "Driver", "ಚಾಲಕ", 12, 4.8, "Bagalkote", "ಬಾಗಲಕೋಟೆ", true),
            Worker("worker64", "Rathnamma", "7612345701", "Cook", "ಅಡುಗೆಯವರು", 18, 4.9, "Mandya", "ಮಂಡ್ಯ", true),
            Worker("worker65", "Siddaramaiah", "7512345702", "Mason", "ಮೇಸ್ತ್ರಿ", 25, 4.5, "Vijayapura", "ವಿಜಯಪುರ", true),
            Worker("worker66", "Kencha", "7412345703", "Security", "ಭದ್ರತಾ ಸಿಬ್ಬಂದಿ", 5, 4.0, "Raichur", "ರಾಯಚೂರು", true),
            Worker("worker67", "Mariyappa", "7312345704", "Carpenter", "ಕಾರ್ಪೆಂಟರ್", 14, 4.7, "Yadgir", "ಯಾದಗಿರಿ", true),
            Worker("worker68", "Channappa", "7212345705", "Painter", "ಪೇಂಟರ್", 9, 4.3, "Gadag", "ಗದಗ್", true),
            Worker("worker69", "Gowramma", "7112345706", "Tailor", "ಟೈಲರ್", 22, 4.8, "Haveri", "ಹಾವೇರಿ", true),
            Worker("worker70", "Bheemappa", "7012345707", "Welder", "ವೆಲ್ಡರ್", 13, 4.4, "Koppal", "ಕೊಪ್ಪಳ", true),
            Worker("worker71", "Nagamma", "6912345708", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 8, 4.6, "Chamarajanagar", "ಚಾಮರಾಜನಗರ", true),
            Worker("worker72", "Shivalingappa", "6812345709", "Mason", "ಮೇಸ್ತ್ರಿ", 16, 4.2, "Ramanagara", "ರಾಮನಗರ", true),
            Worker("worker73", "Parvathamma", "6712345710", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 11, 4.5, "Chikkaballapur", "ಚಿಕ್ಕಬಳ್ಳಾಪುರ", true),
            Worker("worker74", "Hanumanthappa", "6612345711", "Security", "ಭದ್ರತಾ ಸಿಬ್ಬಂದಿ", 10, 4.1, "Chitradurga", "ಚಿತ್ರದುರ್ಗ", true),
            Worker("worker75", "Lakkamma", "6512345712", "Cook", "ಅಡುಗೆಯವರು", 14, 4.7, "Davanagere", "ದಾವಣಗೆರೆ", true),
            Worker("worker76", "Nagaraj S.", "9900112244", "Electrician", "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್", 12, 4.6, "Bengaluru", "ಬೆಂಗಳೂರು", true),
            Worker("worker77", "Pushpa R.", "8811223355", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 9, 4.4, "Mysuru", "ಮೈಸೂರು", true),
            Worker("worker78", "Ganesh M.", "7722334466", "Plumber", "ಪ್ಲಂಬರ್", 7, 4.3, "Hubballi", "ಹುಬ್ಬಳ್ಳಿ", true),
            Worker("worker79", "Lakshmi V.", "6633445577", "Cook", "ಅಡುಗೆಯವರು", 15, 4.9, "Mangaluru", "ಮಂಗಳೂರು", true),
            Worker("worker80", "Santhosh K.", "5544556688", "Driver", "ಚಾಲಕ", 10, 4.5, "Dharwad", "ಧಾರವಾಡ", true),
            Worker("worker81", "Roopa G.", "4455667799", "Tailor", "ಟೈಲರ್", 6, 4.7, "Udupi", "ಉಡುಪಿ", true),
            Worker("worker82", "Chethan B.", "3366778800", "Mason", "ಮೇಸ್ತ್ರಿ", 8, 4.2, "Belagavi", "ಬೆಳಗಾವಿ", true),
            Worker("worker83", "Shashi M.", "2277889911", "Carpenter", "ಕಾರ್ಪೆಂಟರ್", 14, 4.8, "Kalaburagi", "ಕಲಬುರಗಿ", true),
            Worker("worker84", "Bharath P.", "1188990022", "Painter", "ಪೇಂಟರ್", 5, 4.1, "Shivamogga", "ಶಿವಮೊಗ್ಗ", true),
            Worker("worker85", "Suma L.", "9999001133", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 4, 4.5, "Tumakuru", "ತುಮಕೂರು", true),
            Worker("worker86", "Sindhu R.", "8888112244", "Cook", "ಅಡುಗೆಯವರು", 12, 4.7, "Hassan", "ಹಾಸನ", true),
            Worker("worker87", "Harish G.", "7777223355", "Mechanic", "ಮೆಕ್ಯಾನಿಕ್", 9, 4.6, "Bagalkote", "ಬಾಗಲಕೋಟೆ", true),
            Worker("worker88", "Divya S.", "6666334466", "Beautician", "ಬ್ಯೂಟಿಷಿಯನ್", 3, 4.9, "Ballari", "ಬಳ್ಳಾರಿ", true),
            Worker("worker89", "Ramesh K.", "5555445577", "AC Tech", "ಎಸಿ ತಂತ್ರಜ್ಞ", 7, 4.3, "Kolar", "ಕೋಲಾರ", true),
            Worker("worker90", "Savitha M.", "4444556688", "Yoga Instructor", "ಯೋಗ ತರಬೇತುದಾರರು", 5, 5.0, "Vijayapura", "ವಿಜಯಪುರ", true),
            Worker("worker91", "Manjula", "9912345778", "House Maid", "ಮನೆ ಕೆಲಸದವರು", 10, 4.5, "Mandya", "ಮಂಡ್ಯ", true),
            Worker("worker92", "Shivanna", "9812345779", "Mason", "ಮೇಸ್ತ್ರಿ", 20, 4.4, "Raichur", "ರಾಯಚೂರು", true),
            Worker("worker93", "Putta", "9712345780", "Gardener", "ತೋಟಗಾರ", 15, 4.2, "Yadgir", "ಯಾದಗಿರಿ", true),
            Worker("worker94", "Malla", "9612345781", "Security", "ಭದ್ರತಾ ಸಿಬ್ಬಂದಿ", 8, 4.0, "Gadag", "ಗದಗ್", true),
            Worker("worker95", "Gunda", "9512345782", "Driver", "ಚಾಲಕ", 12, 4.6, "Haveri", "ಹಾವೇರಿ", true),
            Worker("worker96", "Thimma", "9412345783", "Plumber", "ಪ್ಲಂಬರ್", 10, 4.3, "Koppal", "ಕೊಪ್ಪಳ", true),
            Worker("worker97", "Bomma", "9312345784", "Carpenter", "ಕಾರ್ಪೆಂಟರ್", 7, 4.2, "Chamarajanagar", "ಚಾಮರಾಜನಗರ", true),
            Worker("worker98", "Sidda", "9212345785", "Painter", "ಪೇಂಟರ್", 9, 4.4, "Ramanagara", "ರಾಮನಗರ", true),
            Worker("worker99", "Mara", "9112345786", "Electrician", "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್", 11, 4.5, "Chikkaballapur", "ಚಿಕ್ಕಬಳ್ಳಾಪುರ", true),
            Worker("worker100", "Kala", "9012345787", "Tailor", "ಟೈಲರ್", 6, 4.7, "Chitradurga", "ಚಿತ್ರದುರ್ಗ", true)
        ).map { it.copy(bio = "Professional ${it.role} with ${it.experience} years of experience.", bioKn = "${it.experience} ವರ್ಷಗಳ ಅನುಭವ ಹೊಂದಿರುವ ವೃತ್ತಿಪರ ${it.roleKn}.") }
    }
}
