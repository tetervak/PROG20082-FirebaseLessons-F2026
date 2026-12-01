package ca.tetervak.firebaselessons.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

import ca.tetervak.firebaselessons.domain.model.AuthUser
import ca.tetervak.firebaselessons.domain.repository.AuthRepository

class FirebaseAuthRepository(
    private val auth: FirebaseAuth
) : AuthRepository {

    override val currentUser: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toDomainModel())
        }

        // Fires immediately with the current auth state upon registration
        auth.addAuthStateListener(listener)

        // Automatically removes the listener when the Flow is cancelled
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user?.toDomainModel()
                ?: return Result.failure(IllegalStateException("User was null after sign-in"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String): Result<AuthUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user?.toDomainModel()
                ?: return Result.failure(IllegalStateException("User was null after sign-up"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun signOut() {
        auth.signOut()
    }

    private fun FirebaseUser.toDomainModel() = AuthUser(
        uid = uid,
        email = email
    )
}