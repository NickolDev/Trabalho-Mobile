package com.example.catalogolivros.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.catalogolivros.ui.detail.BookDetailScreen
import com.example.catalogolivros.ui.favorites.FavoritesScreen
import com.example.catalogolivros.ui.list.BookListScreen

@Composable
fun AppNavigation() {
    // A pilha de navegação é uma lista: adicionar = abrir tela, remover = voltar.
    val backStack = rememberNavBackStack(BookListRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        // Cada tela ganha seu próprio estado salvo e seu próprio ViewModelStore
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<BookListRoute> {
                BookListScreen(
                    onBookClick = { id -> backStack.add(BookDetailRoute(id)) },
                    onFavoritesClick = { backStack.add(FavoritesRoute) }
                )
            }
            entry<FavoritesRoute> {
                FavoritesScreen(
                    onBookClick = { id -> backStack.add(BookDetailRoute(id)) },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            entry<BookDetailRoute> { route ->
                BookDetailScreen(
                    bookId = route.bookId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
