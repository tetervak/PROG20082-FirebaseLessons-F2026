package ca.tetervak.firebaselessons.di

import ca.tetervak.firebaselessons.domain.repository.AuthRepository
import ca.tetervak.firebaselessons.data.repository.FirebaseAuthRepository
import ca.tetervak.firebaselessons.data.repository.FirestoreNoteRepository
import ca.tetervak.firebaselessons.domain.repository.NoteRepository
import ca.tetervak.firebaselessons.ui.auth.AuthViewModel
import ca.tetervak.firebaselessons.ui.notes.NoteViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    // Provide the FirebaseAuth singleton
    single<FirebaseAuth> { Firebase.auth }
    // Provide the Firestore singleton
    single<FirebaseFirestore> { Firebase.firestore }

    // Bind the interface to the Firebase implementation
    single<AuthRepository> { FirebaseAuthRepository(auth = get()) }
    single<NoteRepository> { FirestoreNoteRepository(firestore = get()) }
}

val viewModelModule = module {
    viewModel { AuthViewModel(authRepository = get()) }
    viewModel { NoteViewModel(noteRepository = get(), authRepository = get()) }
}