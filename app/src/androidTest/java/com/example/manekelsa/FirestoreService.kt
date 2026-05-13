package com.example.manekelsa

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.manekelsa.models.Worker
import com.example.manekelsa.services.FirestoreService
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirestoreServiceTest {

    @Test
    fun addWorkerTest() = runBlocking {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser != null) {
            val firestoreService = FirestoreService()

            // The document ID MUST match the logged-in user's UID to pass security rules
            val workerProfile = Worker(
                id = currentUser.uid,
                name = "Charles Frey",
                phone = "5430233580",
                role = "Plumber",
                experience = 14,
                location = "Douglastown",
                isAvailable = true,
                skills = listOf("Plumbing", "Pipe Fitting")
            )

            try {
                firestoreService.addWorker(workerProfile)
                Log.d("Firebase", "Worker stored in Cloud Firestore!")
            } catch (e: Exception) {
                Log.e("Firebase", "Failed to store worker. Error: ${e.localizedMessage}")
            }
        } else {
            Log.e("Firebase", "You MUST sign in first! Security rules block anonymous writes.")
        }
    }
}
