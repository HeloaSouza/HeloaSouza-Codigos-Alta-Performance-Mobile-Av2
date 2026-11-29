package br.edu.fornada.data.local

import android.content.ContentValues
import android.database.Cursor
import br.edu.fornada.domain.TextoBusca
import br.edu.fornada.domain.model.Categoria
import br.edu.fornada.domain.model.FiltroCatalogo
import br.edu.fornada.domain.model.Produto

class ProdutoDao(private val helper: FornadaDbHelper) {

    /** SELECT dinâmico. Os valores vão sempre em "?" (proteção contra SQL Injection). */
    fun buscar(filtro: FiltroCatalogo): List<Produto> {
        val condicoes = mutableListOf<String>()
        val argumentos = mutableListOf<String>()

        filtro.categoria?.let {
            condicoes += "categoria = ?"
            argumentos += it.name
        }
        if (filtro.somenteFavoritos) condicoes += "favorito = 1"
        val texto = TextoBusca.normalizar(filtro.texto)
        if (texto.isNotEmpty()) {
            condicoes += "nome_busca LIKE ? ESCAPE '\\'"
            argumentos += "%${TextoBusca.escaparLike(texto)}%"
        }

        val where = if (condicoes.isEmpty()) "" else "WHERE " + condicoes.joinToString(" AND ")
        return helper.readableDatabase
            .rawQuery("SELECT $COLUNAS FROM produtos $where ORDER BY id", argumentos.toTypedArray())
            .use { c -> buildList { while (c.moveToNext()) add(c.paraProduto()) } }
    }

    fun obter(id: Long): Produto? =
        helper.readableDatabase
            .rawQuery("SELECT $COLUNAS FROM produtos WHERE id = ?", arrayOf(id.toString()))
            .use { c -> if (c.moveToFirst()) c.paraProduto() else null }

    fun definirFavorito(id: Long, favorito: Boolean) {
        val valores = ContentValues().apply { put("favorito", if (favorito) 1 else 0) }
        helper.writableDatabase.update("produtos", valores, "id = ?", arrayOf(id.toString()))
    }

    // A ordem das colunas aqui é a mesma dos índices usados abaixo.
    private fun Cursor.paraProduto() = Produto(
        id = getLong(0),
        nome = getString(1),
        descricao = getString(2),
        categoria = Categoria.valueOf(getString(3)),
        precoCentavos = getLong(4),
        emoji = getString(5),
        favorito = getInt(6) == 1
    )

    private companion object {
        const val COLUNAS = "id, nome, descricao, categoria, preco_centavos, emoji, favorito"
    }
}
