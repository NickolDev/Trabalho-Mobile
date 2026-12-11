package com.example.catalogolivros.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Destinos do app. São @Serializable para que a pilha de navegação
// possa ser salva e restaurada (ex.: ao girar a tela).
@Serializable
data object BookListRoute : NavKey

@Serializable
data object FavoritesRoute : NavKey

@Serializable
data class BookDetailRoute(val bookId: Int) : NavKey
