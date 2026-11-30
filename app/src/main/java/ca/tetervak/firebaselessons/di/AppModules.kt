package ca.tetervak.firebaselessons.di

import ca.tetervak.firebaselessons.domain.repository.AuthRepository
import ca.tetervak.firebaselessons.domain.repository.FirebaseAuthRepository
import ca.tetervak.firebaselessons.ui.auth.AuthViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    // Provide the FirebaseAuth singleton
    single<FirebaseAuth> { Firebase.auth }

    // Bind the interface to the Firebase implementation
    single<AuthRepository> { FirebaseAuthRepository(auth = get()) }
}

val appModule = module {
    viewModel { AuthViewModel(authRepository = get()) }
}