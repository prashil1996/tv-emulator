package com.prashil.tvstreamer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prashil.tvstreamer.ui.TvStreamerApp
import com.prashil.tvstreamer.ui.theme.TvStreamerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TvStreamerTheme {
                TvStreamerApp()
            }
        }
    }
}
