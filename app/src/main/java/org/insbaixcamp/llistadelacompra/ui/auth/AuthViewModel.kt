package org.insbaixcamp.llistadelacompra.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.insbaixcamp.llistadelacompra.data.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repo = AuthRepository()

    var isLoggedIn by mutableStateOf(repo.isLoggedIn())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            error = "Omple tots els camps."
            return
        }
        isLoading = true
        error = null
        viewModelScope.launch {
            repo.signIn(email, password)
                .onSuccess { isLoggedIn = true }
                .onFailure { error = it.localizedMessage ?: "Error d'inici de sessió." }
            isLoading = false
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            error = "Omple tots els camps."
            return
        }
        if (password.length < 6) {
            error = "La contrasenya ha de tenir com a mínim 6 caràcters."
            return
        }
        isLoading = true
        error = null
        viewModelScope.launch {
            repo.register(name, email, password)
                .onSuccess { isLoggedIn = true }
                .onFailure { error = it.localizedMessage ?: "Error en crear el compte." }
            isLoading = false
        }
    }

    fun signOut() {
        repo.signOut()
        isLoggedIn = false
    }

    fun clearError() {
        error = null
    }
}
