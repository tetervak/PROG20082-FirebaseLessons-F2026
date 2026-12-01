package ca.tetervak.firebaselessons.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

import ca.tetervak.firebaselessons.domain.model.Note
data class NoteDto(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)

fun NoteDto.toDomainModel(): Note = Note(
    id = id,
    userId = userId,
    title = title,
    content = content,
    updatedAtMillis = updatedAt?.toDate()?.time ?: 0L
)

fun Note.toDto(): NoteDto = NoteDto(
    id = id,
    userId = userId,
    title = title,
    content = content,
    updatedAt = null // Setting null tells Firestore to populate @ServerTimestamp on write
)