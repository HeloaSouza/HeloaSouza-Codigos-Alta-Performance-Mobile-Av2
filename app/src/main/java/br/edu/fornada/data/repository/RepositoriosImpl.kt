package br.edu.fornada.data.repository

import br.edu.fornada.data.local.CarrinhoDao
import br.edu.fornada.data.local.PedidoDao
import br.edu.fornada.data.local.ProdutoDao
import br.edu.fornada.data.remote.ViaCepApi
import br.edu.fornada.domain.model.*
import br.edu.fornada.domain.repository.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/*
 * Todo acesso a disco e rede passa por withContext(Dispatchers.IO),
 * portanto a thread da interface nunca é bloqueada.
 */

class ProdutoRepositoryImpl(private val dao: ProdutoDao) : ProdutoRepository {
    private val versao = MutableStateFlow(0)
    override val alteracoes = versao.asStateFlow()

    override suspend fun buscar(filtro: FiltroCatalogo) = withContext(Dispatchers.IO) { dao.buscar(filtro) }

    override suspend fun obter(id: Long) = withContext(Dispatchers.IO) { dao.obter(id) }

    override suspend fun definirFavorito(id: Long, favorito: Boolean) {
        withContext(Dispatchers.IO) { dao.definirFavorito(id, favorito) }
        versao.update { it + 1 }
    }
}

class CarrinhoRepositoryImpl(private val dao: CarrinhoDao) : CarrinhoRepository {
    private val estado = MutableStateFlow<List<ItemCarrinho>>(emptyList())
    override val itens: StateFlow<List<ItemCarrinho>> = estado.asStateFlow()

    // Garante que uma leitura antiga não sobrescreva o resultado de uma mais nova.
    private val trava = Mutex()

    private suspend fun executar(escrita: () -> Unit) = trava.withLock {
        estado.value = withContext(Dispatchers.IO) {
            escrita()
            dao.listar()
        }
    }

    override suspend fun recarregar() = executar {}

    override suspend fun adicionar(produtoId: Long, quantidade: Int) =
        executar { dao.adicionar(produtoId, quantidade) }

    override suspend fun definirQuantidade(produtoId: Long, quantidade: Int) =
        executar { dao.definirQuantidade(produtoId, quantidade) }

    override suspend fun remover(produtoId: Long) = executar { dao.remover(produtoId) }
}

class PedidoRepositoryImpl(
    private val dao: PedidoDao,
    private val carrinho: CarrinhoRepository
) : PedidoRepository {
    private val estado = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = estado.asStateFlow()
    private val trava = Mutex()

    override suspend fun recarregar() = trava.withLock {
        estado.value = withContext(Dispatchers.IO) { dao.listar() }
    }

    override suspend fun finalizar(dados: DadosEntrega): Long {
        val id = withContext(Dispatchers.IO) {
            dao.criarAPartirDoCarrinho(dados, System.currentTimeMillis())
        }
        carrinho.recarregar()
        recarregar()
        return id
    }

    override suspend fun atualizarStatus(pedidoId: Long, status: StatusPedido) {
        withContext(Dispatchers.IO) { dao.atualizarStatus(pedidoId, status) }
        recarregar()
    }
}

class CepRepositoryImpl(private val api: ViaCepApi) : CepRepository {
    // ALTA PERFORMANCE: cache em memória evita repetir a mesma requisição.
    private val cache = ConcurrentHashMap<String, Endereco>()

    override suspend fun consultar(cep: String): ResultadoCep {
        cache[cep]?.let { return ResultadoCep.Sucesso(it) }
        return withContext(Dispatchers.IO) {
            try {
                val endereco = api.buscar(cep)
                if (endereco == null) {
                    ResultadoCep.NaoEncontrado
                } else {
                    cache[cep] = endereco
                    ResultadoCep.Sucesso(endereco)
                }
            } catch (e: IOException) {
                ResultadoCep.FalhaDeRede
            } catch (e: JSONException) {
                ResultadoCep.FalhaDeRede
            }
        }
    }
}
