package br.edu.fornada.ui.pedidos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.fornada.domain.FormatadorMoeda
import br.edu.fornada.domain.model.Pedido
import br.edu.fornada.domain.model.StatusPedido
import br.edu.fornada.ui.components.BarraTopo
import br.edu.fornada.ui.components.EstadoVazio
import br.edu.fornada.ui.components.LinhaValor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PedidosScreen(viewModel: PedidosViewModel) {
    val pedidos by viewModel.pedidos.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        BarraTopo("Meus pedidos")
        if (pedidos.isEmpty()) {
            EstadoVazio("📦", "Você ainda não fez nenhum pedido.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pedidos, key = { it.id }) { CartaoPedido(it) }
            }
        }
    }
}

@Composable
private fun CartaoPedido(pedido: Pedido) {
    val data = remember(pedido.criadoEm) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(pedido.criadoEm))
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Pedido nº ${pedido.id} • $data", style = MaterialTheme.typography.titleMedium)
            Text(pedido.status.rotulo, color = MaterialTheme.colorScheme.primary)
            val progresso = (pedido.status.ordinal + 1f) / StatusPedido.entries.size
            LinearProgressIndicator(progress = { progresso }, modifier = Modifier.fillMaxWidth())
            pedido.itens.forEach {
                LinhaValor("${it.quantidade}x ${it.nome}", it.precoCentavos * it.quantidade)
            }
            LinhaValor("Entrega", pedido.taxaEntregaCentavos)
            HorizontalDivider()
            LinhaValor("Total", pedido.totalCentavos, destaque = true)
            Text("${pedido.nomeCliente} • ${pedido.pagamento.rotulo}", style = MaterialTheme.typography.bodySmall)
            Text(pedido.enderecoCompleto, style = MaterialTheme.typography.bodySmall)
        }
    }
}
