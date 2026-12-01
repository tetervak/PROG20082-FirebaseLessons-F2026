package ca.tetervak.firebaselessons.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.tetervak.firebaselessons.ui.auth.AuthScreen
import ca.tetervak.firebaselessons.ui.auth.AuthViewModel
import ca.tetervak.firebaselessons.ui.home.HomeScreen
import ca.tetervak.firebaselessons.ui.notes.NotesScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppRootScreen(authViewModel: AuthViewModel = koinViewModel()) {
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (currentUser == null) {
        AuthScreen(
            uiState = authUiState,
            onSignIn = authViewModel::signIn,
            onSignUp = authViewModel::signUp
        )
    } else {
        NotesScreen(
            onSignOut = authViewModel::signOut
        )
    }
}