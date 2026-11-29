package br.edu.fornada.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.fornada.domain.CalculadoraPedido
import br.edu.fornada.domain.FormatadorMoeda

/** Barra de título. O botão voltar só aparece quando aoVoltar é informado. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraTopo(titulo: String, aoVoltar: (() -> Unit)? = null) {
    TopAppBar(
        title = { Text(titulo) },
        navigationIcon = {
            if (aoVoltar != null) {
                TextButton(
                    onClick = aoVoltar,
                    modifier = Modifier.semantics { contentDescription = "Voltar" }
                ) { Text("←", fontSize = 24.sp) }
            }
        }
    )
}

@Composable
fun IlustracaoProduto(emoji: String, tamanho: Dp = 64.dp) {
    Box(
        modifier = Modifier
            .size(tamanho)
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (tamanho.value / 2).sp)
    }
}

@Composable
fun SeletorQuantidade(
    quantidade: Int,
    aoMudar: (Int) -> Unit,
    minimo: Int = 1
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = { aoMudar(quantidade - 1) },
            enabled = quantidade > minimo,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(48.dp).semantics { contentDescription = "Diminuir quantidade" }
        ) { Text("−", fontSize = 20.sp) }
        Text("$quantidade", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(
            onClick = { aoMudar(quantidade + 1) },
            enabled = quantidade < CalculadoraPedido.QUANTIDADE_MAXIMA,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(48.dp).semantics { contentDescription = "Aumentar quantidade" }
        ) { Text("+", fontSize = 20.sp) }
    }
}

@Composable
fun LinhaValor(rotulo: String, centavos: Long, destaque: Boolean = false) {
    val estilo = if (destaque) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(rotulo, style = estilo, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Text(FormatadorMoeda.formatar(centavos), style = estilo)
    }
}

@Composable
fun ResumoValores(subtotalCentavos: Long) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LinhaValor("Subtotal", subtotalCentavos)
        LinhaValor("Entrega", CalculadoraPedido.taxaEntrega(subtotalCentavos))
        LinhaValor("Total", CalculadoraPedido.total(subtotalCentavos), destaque = true)
    }
}

@Composable
fun EstadoVazio(emoji: String, mensagem: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text(mensagem, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
    }
}
