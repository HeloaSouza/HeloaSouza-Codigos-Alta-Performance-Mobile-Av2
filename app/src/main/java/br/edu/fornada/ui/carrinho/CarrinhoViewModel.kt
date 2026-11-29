package br.edu.fornada.ui.carrinho

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.fornada.domain.repository.CarrinhoRepository
import kotlinx.coroutines.launch

class CarrinhoViewModel(private val repositorio: CarrinhoRepository) : ViewModel() {
    val itens = repositorio.itens

    fun definirQuantidade(produtoId: Long, quantidade: Int) {
        viewModelScope.launch { repositorio.definirQuantidade(produtoId, quantidade) }
    }

    fun remover(produtoId: Long) {
        viewModelScope.launch { repositorio.remover(produtoId) }
    }
}
