package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.navigation.TernakNavGraph
import com.example.ternakku.ui.theme.TernakKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as TernakKuApplication).container
        setContent {
            TernakKuTheme {
                TernakNavGraph(appContainer = appContainer)
            }
        }
    }
}