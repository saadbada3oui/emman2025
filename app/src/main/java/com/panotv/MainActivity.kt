package com.panotv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.panotv.ui.theme.PanoTVTheme
import com.panotv.ui.navigation.PanoNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PanoTVTheme(darkTheme = true) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    PanoNavGraph()
                }
            }
        }
    }
}