package com.example.catalogolivros.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.catalogolivros.CatalogoApp
import com.example.catalogolivros.data.BookRepository

// Pega o repositório único guardado na Application, para entregar aos ViewModels.
@Composable
fun appRepository(): BookRepository =
    (LocalContext.current.applicationContext as CatalogoApp).repository
