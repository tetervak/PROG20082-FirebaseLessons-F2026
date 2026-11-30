package ca.tetervak.firebaselessons

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ca.tetervak.firebaselessons.ui.AppRootScreen
import ca.tetervak.firebaselessons.ui.theme.FirebaseLessonsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseLessonsTheme {
                AppRootScreen()
            }
        }
    }
}