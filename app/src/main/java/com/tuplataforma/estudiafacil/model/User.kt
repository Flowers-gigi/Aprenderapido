package com.tuplataforma.estudiafacil.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String, // Use Firebase UID as Primary Key
    val firstName: String = "",
    val lastName: String = "",
    val birthDate: String = "",
    val gender: String = "",
    val email: String = "",
    val points: Int = 0,
    val profilePictureUrl: String? = null
) {
    // For backward compatibility if needed, or helper
    val name: String get() = "$firstName $lastName".trim().ifEmpty { "Estudiante" }
}
