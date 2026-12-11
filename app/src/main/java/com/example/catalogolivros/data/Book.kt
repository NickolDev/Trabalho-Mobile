package com.example.catalogolivros.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Modelo imutável (todos os campos são val) e serializável com kotlinx.serialization.
// Campos opcionais são anuláveis e têm valor padrão null: se não vierem no JSON, ficam null.
@Serializable
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val year: Int,
    val genre: String,
    @SerialName("cover_color")
    val coverColor: String,
    val pages: Int? = null,
    val subtitle: String? = null,
    val synopsis: String? = null,
    val rating: Double? = null
)

// Livro + informação de favorito, usado pelas telas.
data class BookItem(
    val book: Book,
    val isFavorite: Boolean
)
