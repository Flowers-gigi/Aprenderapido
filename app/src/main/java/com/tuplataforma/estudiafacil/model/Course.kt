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
    val content: String = ""
)
