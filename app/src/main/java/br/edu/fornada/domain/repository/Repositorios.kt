package br.edu.fornada.domain.repository

import br.edu.fornada.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/*
 * Contratos usados pelos ViewModels. A interface gráfica não sabe se os dados
 * vêm do SQLite ou da rede (inversão de dependência).
 */

interface ProdutoRepository {
    /** Muda de valor a cada escrita na tabela de produtos. */
    val alteracoes: Flow<Int>
    suspend fun buscar(filtro: FiltroCatalogo): List<Produto>
    suspend fun obter(id: Long): Produto?
    suspend fun definirFavorito(id: Long, favorito: Boolean)
}

interface CarrinhoRepository {
    val itens: StateFlow<List<ItemCarrinho>>
    suspend fun recarregar()
    suspend fun adicionar(produtoId: Long, quantidade: Int)
    suspend fun definirQuantidade(produtoId: Long, quantidade: Int)
    suspend fun remover(produtoId: Long)
}

interface PedidoRepository {
    val pedidos: StateFlow<List<Pedido>>
    suspend fun recarregar()
    /** Grava o pedido a partir do carrinho e devolve o id gerado. */
    suspend fun finalizar(dados: DadosEntrega): Long
    suspend fun atualizarStatus(pedidoId: Long, status: StatusPedido)
}

sealed interface ResultadoCep {
    data class Sucesso(val endereco: Endereco) : ResultadoCep
    data object NaoEncontrado : ResultadoCep
    data object FalhaDeRede : ResultadoCep
}

interface CepRepository {
    suspend fun consultar(cep: String): ResultadoCep
}
