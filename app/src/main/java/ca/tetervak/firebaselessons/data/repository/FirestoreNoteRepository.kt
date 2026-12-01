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

class FirestoreNoteRepository(
    private val firestore: FirebaseFirestore
) : NoteRepository {

    private val notesCollection = firestore.collection("notes")

    override suspend fun getNotes(userId: String): Result<List<Note>> {
        return try {
            val snapshot = notesCollection
                .whereEqualTo("userId", userId)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val notes = snapshot.toObjects<NoteDto>().map { it.toDomainModel() }
            Result.success(notes)
        } catch (e: Exception) {
            Result.failure(e)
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
