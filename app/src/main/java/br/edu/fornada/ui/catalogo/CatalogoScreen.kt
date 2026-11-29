package br.edu.fornada.ui.catalogo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.fornada.domain.FormatadorMoeda
import br.edu.fornada.domain.model.Categoria
import br.edu.fornada.domain.model.Produto
import br.edu.fornada.ui.components.BarraTopo
import br.edu.fornada.ui.components.EstadoVazio
import br.edu.fornada.ui.components.IlustracaoProduto

@Composable
fun CatalogoScreen(viewModel: CatalogoViewModel, aoAbrirProduto: (Long) -> Unit) {
    val filtro by viewModel.filtro.collectAsStateWithLifecycle()
    val resultado by viewModel.resultado.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        BarraTopo("🥖 Fornada")
        OutlinedTextField(
            value = filtro.texto,
            onValueChange = viewModel::pesquisar,
            label = { Text("Buscar produto") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filtro.categoria == null && !filtro.somenteFavoritos,
                    onClick = { viewModel.filtrarCategoria(null) },
                    label = { Text("Todos") }
                )
            }
            item {
                FilterChip(
                    selected = filtro.somenteFavoritos,
                    onClick = viewModel::mostrarFavoritos,
                    label = { Text("♥ Favoritos") }
                )
            }
            items(Categoria.entries) { categoria ->
                FilterChip(
                    selected = filtro.categoria == categoria,
                    onClick = { viewModel.filtrarCategoria(categoria) },
                    label = { Text(categoria.rotulo) }
                )
            }
        }

        val erro = resultado.erro
        when {
            resultado.carregando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            erro != null -> EstadoVazio("⚠️", erro)
            resultado.produtos.isEmpty() -> EstadoVazio("🔎", "Nenhum produto encontrado.")
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ALTA PERFORMANCE: LazyColumn compõe só o que é visível;
                // a "key" estável permite reaproveitar itens quando a lista muda.
                items(resultado.produtos, key = { it.id }) { produto ->
                    CartaoProduto(
                        produto = produto,
                        aoAbrir = { aoAbrirProduto(produto.id) },
                        aoFavoritar = { viewModel.alternarFavorito(produto) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaoProduto(produto: Produto, aoAbrir: () -> Unit, aoFavoritar: () -> Unit) {
    Card(onClick = aoAbrir, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IlustracaoProduto(produto.emoji)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(produto.nome, style = MaterialTheme.typography.titleMedium)
                Text(produto.categoria.rotulo, style = MaterialTheme.typography.bodySmall)
                Text(
                    FormatadorMoeda.formatar(produto.precoCentavos),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            TextButton(
                onClick = aoFavoritar,
                modifier = Modifier.semantics {
                    contentDescription = if (produto.favorito) "Remover dos favoritos" else "Favoritar"
                }
            ) { Text(if (produto.favorito) "♥" else "♡", fontSize = 24.sp) }
        }
    }
}
