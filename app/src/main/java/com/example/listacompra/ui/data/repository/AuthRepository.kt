package com.example.listacompra.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

// Repositorio encargado del inicio de sesión mediante Firebase Auth
class AuthRepository {
    // Instancia de autenticación de Firebase
    private val auth = FirebaseAuth.getInstance()

    // Realiza el login utilizando la credencial proporcionada por Google
    suspend fun signInWithGoogle(idToken: String): Boolean {
        return try {
            val credencial = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credencial).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}