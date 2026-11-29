package br.edu.fornada.ui.navigation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface Rota {
    data object Catalogo : Rota
    data object Carrinho : Rota
    data object Pedidos : Rota
    data class Detalhe(val produtoId: Long) : Rota
    data object Checkout : Rota
}

/** Pilha de telas. Por ficar em um ViewModel, sobrevive à rotação do aparelho. */
class NavegacaoViewModel : ViewModel() {
    private val _pilha = MutableStateFlow<List<Rota>>(listOf(Rota.Catalogo))
    val pilha = _pilha.asStateFlow()

    fun abrir(rota: Rota) = _pilha.update { if (it.last() == rota) it else it + rota }

    fun voltar() = _pilha.update { if (it.size > 1) it.dropLast(1) else it }

    /** Troca de aba: o catálogo é sempre a base da pilha. */
    fun irParaAba(rota: Rota) {
        _pilha.value = if (rota == Rota.Catalogo) listOf(rota) else listOf(Rota.Catalogo, rota)
    }
}
