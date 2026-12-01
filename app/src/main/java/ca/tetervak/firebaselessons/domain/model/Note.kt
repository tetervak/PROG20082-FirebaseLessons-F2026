package ca.tetervak.firebaselessons.domain.model

data class Note(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val updatedAtMillis: Long = 0L
)
