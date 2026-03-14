package com.tuplataforma.estudiafacil.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val icon: String,
    val category: String = "Otros",
    val content: String = "",
    val schedule: String = "Lunes a Viernes: 4:00 PM - 6:00 PM",
    val price: String = "Gratis",
    val fullInfo: String = "Este curso está diseñado para fortalecer tus conocimientos en el área seleccionada, preparándote para los retos académicos más exigentes."
)
