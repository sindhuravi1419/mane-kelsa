package com.example.manekelsa.services

import com.example.manekelsa.models.Worker
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

class FirestoreService {
    private val db = FirebaseFirestore.getInstance()
    private val workersCollection = db.collection("workers")

    /**
     * Add or Update a worker.
     */
    suspend fun addWorker(worker: Worker) {
        val documentId = worker.id.ifEmpty { null }
        if (documentId != null) {
            // Overwrites existing or creates new with specific ID
            workersCollection.document(documentId).set(worker).await()
        } else {
            // Generates a random ID
            workersCollection.add(worker).await()
        }
    }

    /**
     * Get all workers directly from the Server to avoid showing stale cached data.
     */
    suspend fun getAllWorkers(): List<Worker> {
        // Source.SERVER forces Firestore to ignore local cache
        val snapshot = workersCollection.get(Source.SERVER).await()
        return snapshot.toObjects(Worker::class.java)
    }
}
