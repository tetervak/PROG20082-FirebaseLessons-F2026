package ca.tetervak.firebaselessons.domain.repository

import ca.tetervak.firebaselessons.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(userId: String): Flow<List<Note>>
    suspend fun addNote(note: Note): Result<String>
    suspend fun updateNote(note: Note): Result<Unit>
    suspend fun deleteNote(noteId: String): Result<Unit>
}
