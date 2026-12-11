package com.example.catalogolivros.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catalogolivros.data.BookRepository
import com.example.catalogolivros.ui.appRepository
import com.example.catalogolivros.data.BookItem
import com.example.catalogolivros.ui.DetailUiState
import com.example.catalogolivros.ui.components.BookCover
import com.example.catalogolivros.ui.components.EmptyState
import com.example.catalogolivros.ui.components.ErrorState
import com.example.catalogolivros.ui.components.LoadingState
import com.example.catalogolivros.ui.components.formatRating
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: Int,
    onBack: () -> Unit,
    repository: BookRepository = appRepository(),
    viewModel: BookDetailViewModel = viewModel { BookDetailViewModel(repository, bookId) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Título opcional: só existe quando o livro já foi carregado
    val title: String? = (uiState as? DetailUiState.Success)?.item?.book?.title

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title ?: "Detalhes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (val state = uiState) {
            is DetailUiState.Loading -> LoadingState("Carregando livro...", modifier)
            is DetailUiState.Error -> ErrorState(state.message, viewModel::loadBook, modifier)
            is DetailUiState.NotFound -> EmptyState(
                Icons.AutoMirrored.Filled.MenuBook,
                "Livro não encontrado.",
                modifier
            )
            is DetailUiState.Success -> BookDetailContent(
                item = state.item,
                onToggleFavorite = {
                    val willBeFavorite = !state.item.isFavorite
                    viewModel.onToggleFavorite()
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            if (willBeFavorite) "Adicionado aos favoritos" else "Removido dos favoritos"
                        )
                    }
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun BookDetailContent(
    item: BookItem,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val book = item.book
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        BookCover(
            colorHex = book.coverColor,
            width = 120.dp,
            height = 170.dp,
            iconSize = 56.dp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(16.dp))

        Text(book.title, style = MaterialTheme.typography.headlineSmall)

        // subtitle é String?: o Text só é criado se houver subtítulo
        book.subtitle?.let { subtitle ->
            Text(subtitle, style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(4.dp))
        Text(book.author, style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(16.dp))
        InfoRow(Icons.Filled.Category, "Gênero", book.genre)
        InfoRow(Icons.Filled.CalendarMonth, "Ano", book.year.toString())
        // pages é Int?: mostra "Não informado" quando for null
        InfoRow(Icons.Filled.Description, "Páginas", book.pages?.toString() ?: "Não informado")
        InfoRow(Icons.Filled.Star, "Avaliação", formatRating(book.rating))

        Spacer(Modifier.height(16.dp))
        Text("Sinopse", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            book.synopsis ?: "Sinopse não disponível.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(24.dp))
        if (item.isFavorite) {
            OutlinedButton(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Star, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Remover dos favoritos")
            }
        } else {
            Button(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.StarBorder, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Adicionar aos favoritos")
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
