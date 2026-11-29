package br.edu.fornada.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.fornada.di.AppContainer
import br.edu.fornada.ui.carrinho.CarrinhoScreen
import br.edu.fornada.ui.carrinho.CarrinhoViewModel
import br.edu.fornada.ui.catalogo.CatalogoScreen
import br.edu.fornada.ui.catalogo.CatalogoViewModel
import br.edu.fornada.ui.checkout.CheckoutScreen
import br.edu.fornada.ui.checkout.CheckoutViewModel
import br.edu.fornada.ui.detalhe.DetalheScreen
import br.edu.fornada.ui.detalhe.DetalheViewModel
import br.edu.fornada.ui.pedidos.PedidosScreen
import br.edu.fornada.ui.pedidos.PedidosViewModel

private data class Aba(val rota: Rota, val emoji: String, val rotulo: String)

private val ABAS = listOf(
    Aba(Rota.Catalogo, "🥐", "Cardápio"),
    Aba(Rota.Carrinho, "🧺", "Carrinho"),
    Aba(Rota.Pedidos, "📦", "Pedidos")
)

@Composable
fun FornadaApp(container: AppContainer) {
    val fabrica = viewModelFactory {
        initializer { CatalogoViewModel(container.produtos) }
        initializer { DetalheViewModel(container.produtos, container.carrinho) }
        initializer { CarrinhoViewModel(container.carrinho) }
        initializer {
            CheckoutViewModel(container.carrinho, container.pedidos, container.cep, container.acompanhamento)
        }
        initializer { PedidosViewModel(container.pedidos) }
    }
    val navegacao: NavegacaoViewModel = viewModel()
    val pilha by navegacao.pilha.collectAsStateWithLifecycle()
    val itensCarrinho by container.carrinho.itens.collectAsStateWithLifecycle()
    val atual = pilha.last()

    // Botão "voltar" do Android percorre a pilha antes de fechar o app.
    BackHandler(enabled = pilha.size > 1) { navegacao.voltar() }

    Scaffold(
        bottomBar = {
            if (ABAS.any { it.rota == atual }) {
                NavigationBar {
                    ABAS.forEach { aba ->
                        val quantidade = itensCarrinho.sumOf { it.quantidade }
                        val rotulo = if (aba.rota == Rota.Carrinho && quantidade > 0) {
                            "${aba.rotulo} ($quantidade)"
                        } else {
                            aba.rotulo
                        }
                        NavigationBarItem(
                            selected = atual == aba.rota,
                            onClick = { navegacao.irParaAba(aba.rota) },
                            icon = { Text(aba.emoji, fontSize = 22.sp) },
                            label = { Text(rotulo) }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0)
    ) { margem ->
        // As barras de topo já tratam a área da barra de status.
        val semMenu = ABAS.none { it.rota == atual }
        Box(
            Modifier
                .fillMaxSize()
                .padding(margem)
                .consumeWindowInsets(margem)
                .then(if (semMenu) Modifier.navigationBarsPadding() else Modifier)
        ) {
            when (atual) {
                Rota.Catalogo -> CatalogoScreen(viewModel(factory = fabrica)) {
                    navegacao.abrir(Rota.Detalhe(it))
                }
                is Rota.Detalhe -> DetalheScreen(
                    viewModel = viewModel(factory = fabrica),
                    produtoId = atual.produtoId,
                    aoVoltar = navegacao::voltar,
                    aoVerCarrinho = { navegacao.irParaAba(Rota.Carrinho) }
                )
                Rota.Carrinho -> CarrinhoScreen(viewModel(factory = fabrica)) {
                    navegacao.abrir(Rota.Checkout)
                }
                Rota.Checkout -> CheckoutScreen(
                    viewModel = viewModel(factory = fabrica),
                    aoVoltar = navegacao::voltar,
                    aoConcluir = { navegacao.irParaAba(Rota.Pedidos) }
                )
                Rota.Pedidos -> PedidosScreen(viewModel(factory = fabrica))
            }
        }
    }
}
