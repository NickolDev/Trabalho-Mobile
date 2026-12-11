package com.example.catalogolivros

import android.app.Application
import com.example.catalogolivros.data.BookRepository

// Guarda uma única instância do repositório para o app inteiro.
class CatalogoApp : Application() {
    val repository: BookRepository by lazy { BookRepository(this) }
}
