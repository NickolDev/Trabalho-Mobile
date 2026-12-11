package com.example.catalogolivros

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.catalogolivros.navigation.AppNavigation
import com.example.catalogolivros.ui.theme.CatalogoLivrosTheme

// Única Activity do app. Toda a interface é Jetpack Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatalogoLivrosTheme {
                AppNavigation()
            }
        }
    }
}
