package br.edu.fornada.data.local

import android.content.ContentValues
import br.edu.fornada.domain.CalculadoraPedido
import br.edu.fornada.domain.model.*

class PedidoDao(
    private val helper: FornadaDbHelper,
    private val carrinhoDao: CarrinhoDao
) {
    /**
     * Transação atômica: lê o carrinho, grava o pedido e os itens e esvazia o carrinho.
     * Se qualquer passo falhar, o SQLite desfaz todos (ROLLBACK).
     * O total é calculado com os preços do banco, não com valores vindos da tela.
     */
    fun criarAPartirDoCarrinho(dados: DadosEntrega, agora: Long): Long =
        helper.writableDatabase.emTransacao {
            val itens = carrinhoDao.listar(this)
            check(itens.isNotEmpty()) { "O carrinho está vazio" }

            val subtotal = itens.sumOf { it.subtotalCentavos }
            val e = dados.endereco
            val complemento = if (dados.complemento.isBlank()) "" else " (${dados.complemento})"
            val enderecoCompleto =
                "${e.logradouro}, ${dados.numero}$complemento - ${e.bairro}, ${e.cidade}/${e.uf} - CEP ${e.cep}"

            val pedidoId = insertOrThrow("pedidos", null, ContentValues().apply {
                put("criado_em", agora)
                put("status", StatusPedido.RECEBIDO.name)
                put("nome_cliente", dados.nomeCliente)
                put("telefone", dados.telefone)
                put("endereco", enderecoCompleto)
                put("pagamento", dados.pagamento.name)
                put("taxa_entrega_centavos", CalculadoraPedido.taxaEntrega(subtotal))
                put("total_centavos", CalculadoraPedido.total(subtotal))
            })

            itens.forEach { item ->
                insertOrThrow("pedido_itens", null, ContentValues().apply {
                    put("pedido_id", pedidoId)
                    put("nome", item.nome)
                    put("preco_centavos", item.precoCentavos)
                    put("quantidade", item.quantidade)
                })
            }

            delete("carrinho_itens", null, null)
            pedidoId
        }

    /** ALTA PERFORMANCE: um único JOIN evita o problema N+1 (uma consulta por pedido). */
    fun listar(): List<Pedido> {
        val pedidos = LinkedHashMap<Long, Pedido>()
        val itensPorPedido = HashMap<Long, MutableList<ItemPedido>>()

        helper.readableDatabase.rawQuery(
            """
            SELECT p.id, p.criado_em, p.status, p.nome_cliente, p.endereco, p.pagamento,
                   p.taxa_entrega_centavos, p.total_centavos,
                   i.nome, i.preco_centavos, i.quantidade
            FROM pedidos p
            INNER JOIN pedido_itens i ON i.pedido_id = p.id
            ORDER BY p.id DESC, i.id
            """,
            null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val itens = itensPorPedido.getOrPut(id) { mutableListOf() }
                itens += ItemPedido(c.getString(8), c.getLong(9), c.getInt(10))
                if (id !in pedidos) {
                    pedidos[id] = Pedido(
                        id = id,
                        criadoEm = c.getLong(1),
                        status = StatusPedido.valueOf(c.getString(2)),
                        nomeCliente = c.getString(3),
                        enderecoCompleto = c.getString(4),
                        pagamento = FormaPagamento.valueOf(c.getString(5)),
                        taxaEntregaCentavos = c.getLong(6),
                        totalCentavos = c.getLong(7),
                        itens = itens
                    )
                }
            }
        }
        return pedidos.values.toList()
    }

    fun atualizarStatus(pedidoId: Long, status: StatusPedido) {
        val valores = ContentValues().apply { put("status", status.name) }
        helper.writableDatabase.update("pedidos", valores, "id = ?", arrayOf(pedidoId.toString()))
    }
}
