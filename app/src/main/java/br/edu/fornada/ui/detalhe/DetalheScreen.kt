package br.edu.fornada.ui.detalhe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.fornada.domain.FormatadorMoeda
import br.edu.fornada.ui.components.*

@Composable
fun DetalheScreen(
    viewModel: DetalheViewModel,
    produtoId: Long,
    aoVoltar: () -> Unit,
    aoVerCarrinho: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(produtoId) { viewModel.carregar(produtoId) }

    Column(Modifier.fillMaxSize()) {
        BarraTopo("Detalhes", aoVoltar)
        val produto = estado.produto
        if (estado.carregando) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (produto == null) {
            EstadoVazio("🔎", "Produto não encontrado.")
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IlustracaoProduto(produto.emoji, tamanho = 160.dp)
                Text(produto.nome, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(produto.descricao, textAlign = TextAlign.Center)
                Text(
                    FormatadorMoeda.formatar(produto.precoCentavos),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                SeletorQuantidade(estado.quantidade, viewModel::mudarQuantidade)
                Button(
                    onClick = viewModel::adicionarAoCarrinho,
                    enabled = !estado.salvando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Adicionar • " + FormatadorMoeda.formatar(produto.precoCentavos * estado.quantidade))
                }
                estado.erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (estado.adicionado) {
                    Text("✅ Adicionado ao carrinho!")
                    OutlinedButton(onClick = aoVerCarrinho, modifier = Modifier.fillMaxWidth()) {
                        Text("Ver carrinho")
                    }
                }
            }
        }
    }
}
