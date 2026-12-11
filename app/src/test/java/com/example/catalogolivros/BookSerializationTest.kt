package com.example.catalogolivros

import com.example.catalogolivros.data.Book
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookSerializationTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun camposOpcionaisAusentesViramNull() {
        val text = """{"id":9,"title":"T","author":"A","year":2000,"genre":"G","cover_color":"#000000"}"""
        val book = json.decodeFromString<Book>(text)
        assertNull(book.pages)
        assertNull(book.subtitle)
        assertNull(book.synopsis)
        assertNull(book.rating)
    }

    @Test
    fun serializaEDesserializaSemPerderDados() {
        val original = Book(1, "Livro", "Autor", 1990, "Romance", "#123456", pages = 100, rating = 4.5)
        val text = json.encodeToString(original)
        assertEquals(original, json.decodeFromString<Book>(text))
    }
}
