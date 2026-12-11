package com.example.catalogolivros.ui.list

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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookListViewModel(private val repository: BookRepository) : ViewModel() {

    private val loadResult = MutableStateFlow<LoadResult<List<Book>>>(LoadResult.Loading)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Junta catálogo + favoritos + texto da busca em um único estado para a tela.
    val uiState: StateFlow<ListUiState> =
        combine(loadResult, repository.favoriteIds, _query) { result, favorites, query ->
            when (result) {
                is LoadResult.Loading -> ListUiState.Loading
                is LoadResult.Error -> ListUiState.Error(result.message)
                is LoadResult.Loaded -> {
                    val items = result.data
                        .filter { it.matches(query) }
                        .map { BookItem(it, it.id in favorites) }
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
                LoadResult.Error("Não foi possível carregar o catálogo.")
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onToggleFavorite(bookId: Int) {
        viewModelScope.launch { repository.toggleFavorite(bookId) }
    }

    // Faz a próxima carga falhar, para demonstrar o estado de erro.
    fun simulateErrorAndReload() {
        repository.simulateError = true
        loadBooks()
    }

    private fun Book.matches(query: String): Boolean {
        if (query.isBlank()) return true
        return title.contains(query, ignoreCase = true) ||
            author.contains(query, ignoreCase = true) ||
            genre.contains(query, ignoreCase = true)
    }
}
