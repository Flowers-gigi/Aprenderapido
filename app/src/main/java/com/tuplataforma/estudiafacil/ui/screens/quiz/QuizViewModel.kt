package com.tuplataforma.estudiafacil.ui.screens.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuplataforma.estudiafacil.database.EstudiaDao
import com.tuplataforma.estudiafacil.model.Question
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val isFinished: Boolean = false,
    val isLoading: Boolean = true,
    val selectedOption: String? = null
)

class QuizViewModel(private val dao: EstudiaDao, private val courseId: Int) : ViewModel() {
    var uiState by mutableStateOf(QuizUiState())
        private set

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            val questions = dao.getQuestionsForCourse(courseId)
            uiState = uiState.copy(questions = questions, isLoading = false)
        }
    }

    fun onOptionSelected(option: String) {
        uiState = uiState.copy(selectedOption = option)
    }

    fun nextQuestion() {
        val currentQuestion = uiState.questions[uiState.currentQuestionIndex]
        val isCorrect = uiState.selectedOption == currentQuestion.correctAnswer
        val newScore = if (isCorrect) uiState.score + 1 else uiState.score

        if (uiState.currentQuestionIndex < uiState.questions.size - 1) {
            uiState = uiState.copy(
                currentQuestionIndex = uiState.currentQuestionIndex + 1,
                score = newScore,
                selectedOption = null
            )
        } else {
            uiState = uiState.copy(
                score = newScore,
                isFinished = true
            )
        }
    }
}
