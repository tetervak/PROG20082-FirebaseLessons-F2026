package ca.tetervak.firebaselessons.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await

import ca.tetervak.firebaselessons.data.model.NoteDto
import ca.tetervak.firebaselessons.data.model.toDomainModel
import ca.tetervak.firebaselessons.data.model.toDto
import ca.tetervak.firebaselessons.domain.model.Note
import ca.tetervak.firebaselessons.domain.repository.NoteRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreNoteRepository(
    private val firestore: FirebaseFirestore
) : NoteRepository {

    private val notesCollection = firestore.collection("notes")

    override fun observeNotes(userId: String): Flow<List<Note>> = callbackFlow {
        val query = notesCollection
            .whereEqualTo("userId", userId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                // Propagates Firestore errors (e.g., PERMISSION_DENIED) to the Flow collector
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val notes = snapshot.toObjects<NoteDto>().map { it.toDomainModel() }
                trySend(notes)
            }
        }

        // Detaches the listener when the collector stops collecting (e.g., app backgrounded)
        awaitClose {
            registration.remove()
        }
    }

    override suspend fun addNote(note: Note): Result<String> {
        return try {
            // .add() auto-generates a unique document ID
            val docRef = notesCollection.add(note.toDto()).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateNote(note: Note): Result<Unit> {
        return try {
            // .set() overwrites the document at the given ID
            notesCollection.document(note.id).set(note.toDto()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNote(noteId: String): Result<Unit> {
        return try {
            notesCollection.document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
