package ca.tetervak.firebaselessons

import android.app.Application
import ca.tetervak.firebaselessons.di.viewModelModule
import ca.tetervak.firebaselessons.di.firebaseModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class FirebaseLessonsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@FirebaseLessonsApplication)
            modules(firebaseModule, viewModelModule)
        }
    }
}