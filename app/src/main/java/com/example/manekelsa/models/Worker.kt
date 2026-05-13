package com.example.manekelsa.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.io.Serializable
import java.util.Date

@IgnoreExtraProperties
data class Worker(
    @DocumentId
    @get:Exclude
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val role: String = "",
    val roleKn: String = "",
    val experience: Int = 0,
    val rating: Double = 0.0,
    val location: String = "",
    val locationKn: String = "",
    val isAvailable: Boolean = true,
    val skills: List<String> = emptyList(),
    val bio: String = "",
    val bioKn: String = "",
    val reviewsCount: Int = 0,
    val photoURL: String = "",
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null
) : Serializable
