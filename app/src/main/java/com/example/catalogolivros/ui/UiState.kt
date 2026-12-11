package com.example.catalogolivros.ui

import com.example.catalogolivros.data.BookItem

// Estados possíveis de uma tela que mostra uma lista carregada de forma assíncrona.
sealed interface ListUiState {
    data object Loading : ListUiState
    data class Error(val message: String) : ListUiState
    data object Empty : ListUiState
    data class Success(val books: List<BookItem>) : ListUiState
}

// Estados da tela de detalhes.
sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Error(val message: String) : DetailUiState
    data object NotFound : DetailUiState
    data class Success(val item: BookItem) : DetailUiState
}

// Resultado interno da carga do catálogo (antes de juntar com favoritos/busca).
internal sealed interface LoadResult<out T> {
    data object Loading : LoadResult<Nothing>
    data class Error(val message: String) : LoadResult<Nothing>
    data class Loaded<T>(val data: T) : LoadResult<T>
}
