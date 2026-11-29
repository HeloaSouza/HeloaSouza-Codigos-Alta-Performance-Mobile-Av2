package br.edu.fornada.ui.carrinho

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.fornada.domain.CalculadoraPedido
import br.edu.fornada.domain.FormatadorMoeda
import br.edu.fornada.ui.components.*

@Composable
fun CarrinhoScreen(viewModel: CarrinhoViewModel, aoFinalizar: () -> Unit) {
    val itens by viewModel.itens.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        BarraTopo("Carrinho")
        if (itens.isEmpty()) {
            EstadoVazio("🧺", "Seu carrinho está vazio.\nEscolha algo no cardápio.")
            return@Column
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(itens, key = { it.produtoId }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IlustracaoProduto(item.emoji, tamanho = 48.dp)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(item.nome, style = MaterialTheme.typography.titleMedium)
                                Text(FormatadorMoeda.formatar(item.subtotalCentavos))
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SeletorQuantidade(
                                quantidade = item.quantidade,
                                aoMudar = { viewModel.definirQuantidade(item.produtoId, it) }
                            )
                            TextButton(onClick = { viewModel.remover(item.produtoId) }) { Text("Remover") }
                        }
                    }
                }
            }
        }
        val subtotal = itens.sumOf { it.subtotalCentavos }
        Surface(tonalElevation = 3.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ResumoValores(subtotal)
                if (CalculadoraPedido.taxaEntrega(subtotal) > 0) {
                    val falta = CalculadoraPedido.FRETE_GRATIS_A_PARTIR_CENTAVOS - subtotal
                    Text(
                        "Faltam ${FormatadorMoeda.formatar(falta)} para entrega grátis",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(onClick = aoFinalizar, modifier = Modifier.fillMaxWidth()) {
                    Text("Continuar para entrega")
                }
            }
        }
    }
}
