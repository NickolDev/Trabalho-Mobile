package com.example.catalogolivros.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catalogolivros.data.Book
import com.example.catalogolivros.data.BookItem
import com.example.catalogolivros.data.BookRepository
import com.example.catalogolivros.ui.DetailUiState
import com.example.catalogolivros.ui.LoadResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookDetailViewModel(
    private val repository: BookRepository,
    private val bookId: Int
) : ViewModel() {

    // Book? porque o id pode não existir no catálogo.
    private val loadResult = MutableStateFlow<LoadResult<Book?>>(LoadResult.Loading)

    val uiState: StateFlow<DetailUiState> =
        combine(loadResult, repository.favoriteIds) { result, favorites ->
            when (result) {
                is LoadResult.Loading -> DetailUiState.Loading
                is LoadResult.Error -> DetailUiState.Error(result.message)
                is LoadResult.Loaded -> {
                    val book = result.data
                    if (book == null) {
                        DetailUiState.NotFound
                    } else {
                        DetailUiState.Success(BookItem(book, book.id in favorites))
                    }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    init {
        loadBook()
    }

    fun loadBook() {
        loadResult.value = LoadResult.Loading
        viewModelScope.launch {
            loadResult.value = try {
                LoadResult.Loaded(repository.getBookById(bookId))
            } catch (e: Exception) {
                LoadResult.Error("Não foi possível carregar o livro.")
            }
        }
    }

    fun onToggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(bookId) }
    }
}
