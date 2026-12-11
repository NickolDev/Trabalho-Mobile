package com.example.catalogolivros.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

// Formato do arquivo de favoritos salvo no armazenamento interno.
@Serializable
private data class FavoritesFile(val ids: List<Int> = emptyList())

/**
 * Fonte de dados do app.
 *
 * - O catálogo vem de assets/books.json e é desserializado com kotlinx.serialization.
 * - Os favoritos são serializados em JSON e salvos em um arquivo interno, então
 *   continuam marcados depois que o app é fechado.
 * - Tudo roda em coroutines no Dispatchers.IO para não travar a interface.
 */
class BookRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val favoritesFile = File(context.filesDir, "favorites.json")
    private val mutex = Mutex()

    private var cachedBooks: List<Book>? = null

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    // Quando true, a próxima carga falha de propósito (para mostrar o estado de erro).
    var simulateError: Boolean = false

    suspend fun getBooks(): List<Book> = withContext(Dispatchers.IO) {
        // Simula a demora de uma requisição de rede
        delay(1_200)

        if (simulateError) {
            simulateError = false
            throw IOException("Falha simulada de conexão")
        }

        mutex.withLock {
            if (!favoritesLoaded) loadFavorites()
            cachedBooks ?: loadBooksFromAssets().also { cachedBooks = it }
        }
    }

    suspend fun getBookById(id: Int): Book? {
        return getBooks().find { it.id == id }
    }

    private var favoritesLoaded = false

    // Lê o arquivo de favoritos (desserialização). Chamado uma vez, na primeira carga.
    private fun loadFavorites() {
        val ids = if (favoritesFile.exists()) {
            try {
                json.decodeFromString<FavoritesFile>(favoritesFile.readText()).ids.toSet()
            } catch (e: Exception) {
                // Arquivo corrompido: começa do zero
                emptySet()
            }
        } else {
            emptySet()
        }
        _favoriteIds.value = ids
        favoritesLoaded = true
    }

    // Marca/desmarca e salva a lista de favoritos em JSON (serialização).
    suspend fun toggleFavorite(id: Int) = withContext(Dispatchers.IO) {
        mutex.withLock {
            _favoriteIds.update { current ->
                if (id in current) current - id else current + id
            }
            val content = json.encodeToString(FavoritesFile(_favoriteIds.value.sorted()))
            favoritesFile.writeText(content)
        }
    }

    private fun loadBooksFromAssets(): List<Book> {
        val text = context.assets.open("books.json").bufferedReader().use { it.readText() }
        return json.decodeFromString<List<Book>>(text)
    }
}
