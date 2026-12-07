package ca.tetervak.firebaselessons.ui.notes

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

import ca.tetervak.firebaselessons.domain.model.Note
import ca.tetervak.firebaselessons.domain.repository.AuthRepository
import ca.tetervak.firebaselessons.domain.repository.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

data class NoteListUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class NoteViewModel(
    private val noteRepository: NoteRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val mutationError = MutableStateFlow<String?>(null)

    @ExperimentalCoroutinesApi
    private val notesStream = authRepository.currentUser.flatMapLatest { user ->
        if (user == null) {
            flowOf(NoteListUiState(notes = emptyList(), isLoading = false))
        } else {
            noteRepository.observeNotes(user.uid)
                .map { notes -> NoteListUiState(notes = notes, isLoading = false) }
                .onStart { emit(NoteListUiState(isLoading = true)) }
                .catch { error ->
                    emit(NoteListUiState(isLoading = false, errorMessage = error.localizedMessage))
                }
        }
    }

    @ExperimentalCoroutinesApi
    val uiState: StateFlow<NoteListUiState> = combine(
        notesStream,
        mutationError
    ) { streamState, error ->
        streamState.copy(errorMessage = error ?: streamState.errorMessage)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteListUiState(isLoading = true)
    )

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val uid = authRepository.currentUser.firstOrNull()?.uid ?: return@launch
            mutationError.value = null
            val newNote = Note(userId = uid, title = title.trim(), content = content.trim())

            noteRepository.addNote(newNote).onFailure { error ->
                mutationError.value = error.localizedMessage
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            mutationError.value = null
            noteRepository.deleteNote(noteId).onFailure { error ->
                mutationError.value = error.localizedMessage
            }
        }
    }
}