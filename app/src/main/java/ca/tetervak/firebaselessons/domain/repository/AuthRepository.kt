package ca.tetervak.firebaselessons.domain.repository

import ca.tetervak.firebaselessons.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    // Emits the current user, or null when signed out
    val currentUser: Flow<AuthUser?>

    suspend fun signIn(email: String, password: String): Result<AuthUser>
    suspend fun signUp(email: String, password: String): Result<AuthUser>
    fun signOut()
}