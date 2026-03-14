package com.tuplataforma.estudiafacil.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tuplataforma.estudiafacil.model.User
import com.tuplataforma.estudiafacil.model.Course
import com.tuplataforma.estudiafacil.model.Question
import kotlinx.coroutines.flow.Flow

@Dao
interface EstudiaDao {
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): User?

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observeUserByUid(uid: String): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM courses")
    suspend fun getAllCourses(): List<Course>

    @Insert
    suspend fun insertCourses(courses: List<Course>)

    @Query("SELECT * FROM questions WHERE courseId = :courseId")
    suspend fun getQuestionsForCourse(courseId: Int): List<Question>

    @Insert
    suspend fun insertQuestions(questions: List<Question>)

    @Query("DELETE FROM questions")
    suspend fun deleteAllQuestions()

    @Query("DELETE FROM courses")
    suspend fun deleteAllCourses()
}
