package com.example.catalogolivros

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

// Percorre o fluxo principal: lista -> busca -> detalhes -> favoritar -> voltar -> favoritos.
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AppFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun fluxoCompletoEntreAsTresTelas() {
        // Lista: primeiro aparece o carregamento, depois os livros
        composeRule.onNodeWithText("Carregando catálogo...").assertExists()
        waitForText("Dom Casmurro")

        // Busca: filtra a lista e mostra o estado de lista vazia quando nada combina
        composeRule.onNode(hasSetTextAction()).performTextInput("xyz")
        waitForText("Nenhum livro encontrado para \"xyz\".")
        composeRule.onNode(hasSetTextAction()).performTextClearance()
        composeRule.onNode(hasSetTextAction()).performTextInput("Pragmático")
        waitForText("Livros: 1")

        // Detalhes: livro sem número de páginas mostra o texto padrão
        composeRule.onNodeWithText("O Programador Pragmático").performClick()
        waitForText("Sinopse não disponível.")
        composeRule.onNodeWithText("Não informado").assertExists()

        // Favorita e volta
        composeRule.onNodeWithText("Adicionar aos favoritos").performScrollTo().performClick()
        waitForText("Remover dos favoritos")
        composeRule.onNodeWithContentDescription("Voltar").performClick()

        // Favoritos: o livro favoritado aparece na terceira tela
        waitForText("Livros: 1")
        composeRule.onNodeWithContentDescription("Ver favoritos").performClick()
        waitForText("Meus favoritos")
        waitForText("O Programador Pragmático")
    }

    @Test
    fun mostraEstadoDeErroEPermiteTentarDeNovo() {
        waitForText("Dom Casmurro")
        composeRule.onNodeWithContentDescription("Mais opções").performClick()
        composeRule.onNodeWithText("Simular erro de conexão").performClick()
        waitForText("Não foi possível carregar o catálogo.")
        composeRule.onNodeWithText("Tentar novamente").performClick()
        waitForText("Dom Casmurro")
    }
}
