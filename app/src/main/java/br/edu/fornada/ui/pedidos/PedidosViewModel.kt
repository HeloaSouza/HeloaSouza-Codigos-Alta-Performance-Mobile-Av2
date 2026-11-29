package br.edu.fornada.ui.pedidos

import androidx.lifecycle.ViewModel
import br.edu.fornada.domain.repository.PedidoRepository

class PedidosViewModel(repositorio: PedidoRepository) : ViewModel() {
    val pedidos = repositorio.pedidos
}
