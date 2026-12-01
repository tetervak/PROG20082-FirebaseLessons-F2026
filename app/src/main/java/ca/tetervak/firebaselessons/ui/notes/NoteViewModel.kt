package ca.tetervak.firebaselessons.ui.notes

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import ca.tetervak.firebaselessons.domain.model.Note
import ca.tetervak.firebaselessons.domain.repository.AuthRepository
import ca.tetervak.firebaselessons.domain.repository.NoteRepository

data class NoteListUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class NoteViewModel(
    private val noteRepository: NoteRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteListUiState())
    val uiState: StateFlow<NoteListUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    fun loadNotes() {
        viewModelScope.launch {
            val uid = authRepository.currentUser.firstOrNull()?.uid ?: return@launch
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            noteRepository.getNotes(uid)
                .onSuccess { notes ->
                    _uiState.update { it.copy(notes = notes, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage) }
                    Log.e(TAG, "loadNotes: ${error.localizedMessage}")
                }
        }
    }

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val uid = authRepository.currentUser.firstOrNull()?.uid ?: return@launch
            val newNote = Note(userId = uid, title = title.trim(), content = content.trim())

            noteRepository.addNote(newNote)
                .onSuccess { loadNotes() }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.localizedMessage) }
                    Log.e(TAG, "addNote: ${error.localizedMessage}")
                }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            noteRepository.deleteNote(noteId)
                .onSuccess { loadNotes() }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.localizedMessage) }
                    Log.e(TAG, "deleteNote: ${error.localizedMessage}")
                }
        }
    }

    companion object{
        const val TAG = "NoteViewModel"
    }
}
