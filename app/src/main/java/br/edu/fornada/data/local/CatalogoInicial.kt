package br.edu.fornada.data.local

import br.edu.fornada.domain.model.Categoria
import br.edu.fornada.domain.model.Categoria.*

data class ProdutoSemente(
    val nome: String,
    val descricao: String,
    val categoria: Categoria,
    val precoCentavos: Long,
    val emoji: String
)

/** Carga inicial gravada no SQLite apenas na criação do banco. */
val CATALOGO_INICIAL = listOf(
    ProdutoSemente("Pão de Fermentação Natural", "Levain, casca crocante e miolo aberto. 500 g.", PAES, 2200, "🍞"),
    ProdutoSemente("Baguete Francesa", "Assada várias vezes ao dia. 250 g.", PAES, 900, "🥖"),
    ProdutoSemente("Croissant de Manteiga", "Massa folhada com manteiga de verdade.", PAES, 1100, "🥐"),
    ProdutoSemente("Bagel com Gergelim", "Cozido e depois assado, macio por dentro.", PAES, 850, "🥯"),
    ProdutoSemente("Bolo de Cenoura", "Fatia generosa com cobertura de chocolate.", DOCES, 1200, "🍰"),
    ProdutoSemente("Cookie de Chocolate", "Borda crocante e centro cremoso.", DOCES, 750, "🍪"),
    ProdutoSemente("Sonho de Creme", "Receita clássica com creme de baunilha.", DOCES, 800, "🍩"),
    ProdutoSemente("Torta de Maçã", "Maçã, canela e massa amanteigada.", DOCES, 1400, "🥧"),
    ProdutoSemente("Pão de Queijo (6 un.)", "Queijo meia cura, quentinho.", SALGADOS, 1300, "🧀"),
    ProdutoSemente("Sanduíche da Casa", "Pão natural, queijo, tomate e folhas.", SALGADOS, 1900, "🥪"),
    ProdutoSemente("Empada de Frango", "Massa que desmancha e recheio cremoso.", SALGADOS, 950, "🥟"),
    ProdutoSemente("Café Coado", "Grãos brasileiros, 200 ml.", BEBIDAS, 600, "☕"),
    ProdutoSemente("Suco de Laranja", "Espremido na hora, 300 ml.", BEBIDAS, 1000, "🍊"),
    ProdutoSemente("Chocolate Quente", "Cremoso, feito com cacau, 250 ml.", BEBIDAS, 1250, "🍫")
)
