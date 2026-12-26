package com.prietomartinez.techchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prietomartinez.techchallenge.ui.home.HomeScreen
import com.prietomartinez.techchallenge.ui.theme.SingAlongTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SingAlongTheme {
                // Tapping a track opens its details once feature/track-details adds navigation.
                HomeScreen(onTrackClick = {})
            }
        }
    }
}
