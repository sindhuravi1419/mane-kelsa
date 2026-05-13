package com.example.manekelsa.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class Review(
    val id: String = "",
    val workerId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val rating: Int = 0,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
