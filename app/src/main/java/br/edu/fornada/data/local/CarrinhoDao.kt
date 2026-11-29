package br.edu.fornada.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import br.edu.fornada.domain.CalculadoraPedido
import br.edu.fornada.domain.model.ItemCarrinho

class CarrinhoDao(private val helper: FornadaDbHelper) {

    fun listar(db: SQLiteDatabase = helper.readableDatabase): List<ItemCarrinho> =
        db.rawQuery(
            """
            SELECT p.id, p.nome, p.emoji, p.preco_centavos, c.quantidade
            FROM carrinho_itens c
            INNER JOIN produtos p ON p.id = c.produto_id
            ORDER BY p.nome
            """,
            null
        ).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(ItemCarrinho(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3), c.getInt(4)))
                }
            }
        }

    /** Soma à quantidade existente (limitada ao máximo) ou insere um item novo. */
    fun adicionar(produtoId: Long, quantidade: Int) {
        helper.writableDatabase.emTransacao {
            val atual = rawQuery(
                "SELECT quantidade FROM carrinho_itens WHERE produto_id = ?",
                arrayOf(produtoId.toString())
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }

            val nova = (atual + quantidade).coerceIn(1, CalculadoraPedido.QUANTIDADE_MAXIMA)
            val valores = ContentValues().apply {
                put("produto_id", produtoId)
                put("quantidade", nova)
            }
            insertWithOnConflict("carrinho_itens", null, valores, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    fun definirQuantidade(produtoId: Long, quantidade: Int) {
        if (quantidade <= 0) {
            remover(produtoId)
            return
        }
        val valores = ContentValues().apply {
            put("quantidade", quantidade.coerceAtMost(CalculadoraPedido.QUANTIDADE_MAXIMA))
        }
        helper.writableDatabase.update("carrinho_itens", valores, "produto_id = ?", arrayOf(produtoId.toString()))
    }

    fun remover(produtoId: Long) {
        helper.writableDatabase.delete("carrinho_itens", "produto_id = ?", arrayOf(produtoId.toString()))
    }
}
