package org.insbaixcamp.llistadelacompra.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val users = FirebaseFirestore.getInstance().collection("users")

    val currentUser: FirebaseUser? get() = auth.currentUser

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun currentEmail(): String = auth.currentUser?.email.orEmpty()

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("No s'ha pogut iniciar sessió.")
        upsertUser(user.uid, user.email ?: email.trim(), user.displayName ?: email.substringBefore("@"))
    }

    suspend fun register(name: String, email: String, password: String): Result<Unit> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("No s'ha pogut crear el compte.")
        user.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
        ).await()
        upsertUser(user.uid, user.email ?: email.trim(), name.trim())
    }

    suspend fun signInWithGoogle(idToken: String): Result<Unit> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val user = result.user ?: error("No s'ha pogut iniciar sessió amb Google.")
        upsertUser(
            uid = user.uid,
            email = user.email.orEmpty(),
            name = user.displayName ?: user.email?.substringBefore("@").orEmpty().ifBlank { "Usuari" }
        )
    }

    private suspend fun upsertUser(uid: String, email: String, name: String) {
        val data = mapOf(
            "email" to email.trim().lowercase(),
            "displayName" to name,
            "updatedAt" to System.currentTimeMillis(),
        )
        users.document(uid).set(data, SetOptions.merge()).await()
    }

    fun signOut() {
        auth.signOut()
    }
}
