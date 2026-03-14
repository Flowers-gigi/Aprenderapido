package com.tuplataforma.estudiafacil.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tuplataforma.estudiafacil.model.User
import com.tuplataforma.estudiafacil.model.Course
import com.tuplataforma.estudiafacil.model.Question

@Database(entities = [User::class, Course::class, Question::class], version = 4)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): EstudiaDao
}
