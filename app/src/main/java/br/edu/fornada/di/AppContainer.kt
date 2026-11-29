package br.edu.fornada.di

import android.content.Context
import br.edu.fornada.data.local.*
import br.edu.fornada.data.remote.ViaCepApi
import br.edu.fornada.data.repository.*
import br.edu.fornada.domain.repository.*
import br.edu.fornada.notification.AcompanhamentoPedidos
import br.edu.fornada.notification.Notificador
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Injeção de dependência manual: um único lugar monta os objetos do app. */
class AppContainer(context: Context) {
    val escopoApp = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val banco = FornadaDbHelper(context)
    private val carrinhoDao = CarrinhoDao(banco)

    val produtos: ProdutoRepository = ProdutoRepositoryImpl(ProdutoDao(banco))
    val carrinho: CarrinhoRepository = CarrinhoRepositoryImpl(carrinhoDao)
    val pedidos: PedidoRepository = PedidoRepositoryImpl(PedidoDao(banco, carrinhoDao), carrinho)
    val cep: CepRepository = CepRepositoryImpl(ViaCepApi())
    val acompanhamento = AcompanhamentoPedidos(escopoApp, pedidos, Notificador(context))
}
