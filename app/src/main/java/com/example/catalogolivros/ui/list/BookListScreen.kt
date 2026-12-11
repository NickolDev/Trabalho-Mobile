package com.example.catalogolivros.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catalogolivros.data.BookRepository
import com.example.catalogolivros.ui.appRepository
import com.example.catalogolivros.R
import androidx.compose.ui.res.stringResource
import com.example.catalogolivros.ui.ListUiState
import com.example.catalogolivros.ui.components.BookCard
import com.example.catalogolivros.ui.components.EmptyState
import com.example.catalogolivros.ui.components.ErrorState
import com.example.catalogolivros.ui.components.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    onBookClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    repository: BookRepository = appRepository(),
    viewModel: BookListViewModel = viewModel { BookListViewModel(repository) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(Icons.Filled.Star, contentDescription = "Ver favoritos")
                    }
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Mais opções")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Recarregar") },
                            onClick = {
                                menuOpen = false
                                viewModel.loadBooks()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Simular erro de conexão") },
                            onClick = {
                                menuOpen = false
                                viewModel.simulateErrorAndReload()
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar por título, autor ou gênero") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpar busca")
                        }
                    }
                },
                singleLine = true
            )

            // Cada estado da operação assíncrona tem um feedback próprio
            when (val state = uiState) {
                is ListUiState.Loading -> LoadingState("Carregando catálogo...")
                is ListUiState.Error -> ErrorState(state.message, onRetry = viewModel::loadBooks)
                is ListUiState.Empty -> EmptyState(
                    Icons.Filled.SearchOff,
                    "Nenhum livro encontrado para \"$query\"."
                )
                is ListUiState.Success -> {
                    Text(
                        "Livros: ${state.books.size}",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyColumn(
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
    }
}
