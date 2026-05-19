package com.example.swasthsathi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.swasthsathi.ui.theme.SwasthSathiTheme
import com.example.swasthsathi.ui.navigation.SwasthNavGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwasthSathiTheme {
                SwasthNavGraph()
            }
        }
    }
}