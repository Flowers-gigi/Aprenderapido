package com.tuplataforma.estudiafacil.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tuplataforma.estudiafacil.database.EstudiaDao
import com.tuplataforma.estudiafacil.model.User
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class RegisterUiState(
    val step: Int = 1,
    val firstName: String = "",
    val lastName: String = "",
    val birthDate: String = "",
    val gender: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class RegisterViewModel(private val dao: EstudiaDao) : ViewModel() {
    var uiState by mutableStateOf(RegisterUiState())
        private set

    private val auth = FirebaseAuth.getInstance()

    fun updateState(newState: RegisterUiState) {
        uiState = newState.copy(errorMessage = null)
    }

    fun nextStep() {
        if (uiState.firstName.isBlank() || uiState.lastName.isBlank() || 
            uiState.birthDate.isBlank() || uiState.gender.isBlank()) {
            uiState = uiState.copy(errorMessage = "Por favor completa todos los campos")
            return
        }
        uiState = uiState.copy(step = 2)
    }

    fun prevStep() {
        uiState = uiState.copy(step = 1)
    }

    fun register() {
        if (uiState.email.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Completa correo y contraseña")
            return
        }
        if (uiState.password != uiState.confirmPassword) {
            uiState = uiState.copy(errorMessage = "Las contraseñas no coinciden")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try {
                val result = auth.createUserWithEmailAndPassword(uiState.email, uiState.password).await()
                val firebaseUser = result.user
                if (firebaseUser != null) {
                    val newUser = User(
                        uid = firebaseUser.uid,
                        firstName = uiState.firstName,
                        lastName = uiState.lastName,
                        birthDate = uiState.birthDate,
                        gender = uiState.gender,
                        email = uiState.email
                    )
                    dao.insertUser(newUser)
                    uiState = uiState.copy(isLoading = false, isSuccess = true)
                }
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, errorMessage = e.localizedMessage)
            }
        }
    }
}
