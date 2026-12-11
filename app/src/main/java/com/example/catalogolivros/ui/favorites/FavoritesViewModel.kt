package com.example.catalogolivros.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catalogolivros.data.Book
import com.example.catalogolivros.data.BookItem
import com.example.catalogolivros.data.BookRepository
import com.example.catalogolivros.ui.ListUiState
import com.example.catalogolivros.ui.LoadResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: BookRepository) : ViewModel() {

    private val loadResult = MutableStateFlow<LoadResult<List<Book>>>(LoadResult.Loading)

    val uiState: StateFlow<ListUiState> =
        combine(loadResult, repository.favoriteIds) { result, favorites ->
            when (result) {
                is LoadResult.Loading -> ListUiState.Loading
                is LoadResult.Error -> ListUiState.Error(result.message)
                is LoadResult.Loaded -> {
                    val items = result.data
                        .filter { it.id in favorites }
                        .map { BookItem(it, isFavorite = true) }
                    if (items.isEmpty()) ListUiState.Empty else ListUiState.Success(items)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListUiState.Loading)

    init {
        loadBooks()
    }

    fun loadBooks() {
        loadResult.value = LoadResult.Loading
        viewModelScope.launch {
            loadResult.value = try {
                LoadResult.Loaded(repository.getBooks())
            } catch (e: Exception) {
                LoadResult.Error("Não foi possível carregar os favoritos.")
            }
        }
    }

    fun onToggleFavorite(bookId: Int) {
        viewModelScope.launch { repository.toggleFavorite(bookId) }
    }
}
