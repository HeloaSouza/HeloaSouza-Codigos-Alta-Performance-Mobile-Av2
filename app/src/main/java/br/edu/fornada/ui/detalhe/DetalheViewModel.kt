package br.edu.fornada.ui.detalhe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.fornada.domain.CalculadoraPedido
import br.edu.fornada.domain.model.Produto
import br.edu.fornada.domain.repository.CarrinhoRepository
import br.edu.fornada.domain.repository.ProdutoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalheEstado(
    val carregando: Boolean = true,
    val produto: Produto? = null,
    val quantidade: Int = 1,
    val salvando: Boolean = false,
    val adicionado: Boolean = false,
    val erro: String? = null
)

class DetalheViewModel(
    private val produtos: ProdutoRepository,
    private val carrinho: CarrinhoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(DetalheEstado())
    val estado = _estado.asStateFlow()

    fun carregar(produtoId: Long) {
        // Ao girar a tela, mantém a quantidade que o usuário já escolheu.
        val atual = _estado.value
        if (atual.produto?.id == produtoId && !atual.adicionado) return
        _estado.value = DetalheEstado()
        viewModelScope.launch {
            val produto = produtos.obter(produtoId)
            _estado.value = DetalheEstado(carregando = false, produto = produto)
        }
    }

    fun mudarQuantidade(valor: Int) = _estado.update {
        it.copy(quantidade = valor.coerceIn(1, CalculadoraPedido.QUANTIDADE_MAXIMA))
    }

    fun adicionarAoCarrinho() {
        val atual = _estado.value
        val produto = atual.produto ?: return
        if (atual.salvando) return // evita toque duplo
        _estado.update { it.copy(salvando = true, erro = null) }
        viewModelScope.launch {
            try {
                carrinho.adicionar(produto.id, atual.quantidade)
                _estado.update { it.copy(salvando = false, adicionado = true) }
            } catch (e: android.database.SQLException) {
                _estado.update { it.copy(salvando = false, erro = "Não foi possível salvar no carrinho.") }
            }
        }
    }
}
