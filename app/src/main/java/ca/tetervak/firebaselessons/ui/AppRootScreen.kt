package ca.tetervak.firebaselessons.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.tetervak.firebaselessons.ui.auth.AuthScreen
import ca.tetervak.firebaselessons.ui.auth.AuthViewModel
import ca.tetervak.firebaselessons.ui.home.HomeScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppRootScreen(viewModel: AuthViewModel = koinViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (currentUser == null) {
        AuthScreen(
            uiState = uiState,
            onSignIn = viewModel::signIn,
            onSignUp = viewModel::signUp
        )
    } else {
        HomeScreen(
            user = currentUser!!,
            onSignOut = viewModel::signOut
        )
    }
}