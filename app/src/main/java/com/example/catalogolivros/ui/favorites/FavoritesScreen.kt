package com.example.catalogolivros.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catalogolivros.data.BookRepository
import com.example.catalogolivros.ui.appRepository
import com.example.catalogolivros.ui.ListUiState
import com.example.catalogolivros.ui.components.BookCard
import com.example.catalogolivros.ui.components.EmptyState
import com.example.catalogolivros.ui.components.ErrorState
import com.example.catalogolivros.ui.components.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBookClick: (Int) -> Unit,
    onBack: () -> Unit,
    repository: BookRepository = appRepository(),
    viewModel: FavoritesViewModel = viewModel { FavoritesViewModel(repository) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meus favoritos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (val state = uiState) {
            is ListUiState.Loading -> LoadingState("Carregando favoritos...", modifier)
            is ListUiState.Error -> ErrorState(state.message, viewModel::loadBooks, modifier)
            is ListUiState.Empty -> EmptyState(
                Icons.Filled.StarBorder,
                "Você ainda não tem favoritos.\nToque na estrela de um livro para salvá-lo aqui.",
                modifier
            )
            is ListUiState.Success -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.books, key = { it.book.id }) { item ->
                    BookCard(
                        item = item,
                        onClick = { onBookClick(item.book.id) },
                        onToggleFavorite = { viewModel.onToggleFavorite(item.book.id) }
                    )
                }
            }
        }
    }
}
