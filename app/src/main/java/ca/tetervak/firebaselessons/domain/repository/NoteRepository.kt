package ca.tetervak.firebaselessons.domain.repository

import ca.tetervak.firebaselessons.domain.model.Note

interface NoteRepository {
    suspend fun getNotes(userId: String): Result<List<Note>>
    suspend fun addNote(note: Note): Result<String>
    suspend fun updateNote(note: Note): Result<Unit>
    suspend fun deleteNote(noteId: String): Result<Unit>
}
