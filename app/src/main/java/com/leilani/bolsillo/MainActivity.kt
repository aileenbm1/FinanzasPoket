package com.leilani.bolsillo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.navigation.BolsilloNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            BolsilloTheme {
                BolsilloNavHost()
            }
        }
    }
}
