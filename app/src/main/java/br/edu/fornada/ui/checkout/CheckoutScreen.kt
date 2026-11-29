package br.edu.fornada.ui.checkout

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.fornada.domain.Campo
import br.edu.fornada.domain.model.FormaPagamento
import br.edu.fornada.ui.components.BarraTopo
import br.edu.fornada.ui.components.ResumoValores

@Composable
fun CheckoutScreen(viewModel: CheckoutViewModel, aoVoltar: () -> Unit, aoConcluir: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val itens by viewModel.carrinho.itens.collectAsStateWithLifecycle()
    val f = estado.formulario

    // O pedido é gravado com ou sem a permissão; ela só habilita os avisos.
    val pedirPermissao = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.finalizar() }

    LaunchedEffect(estado.pedidoConcluido) {
        if (estado.pedidoConcluido != null) {
            viewModel.consumirConclusao()
            aoConcluir()
        }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        BarraTopo("Entrega e pagamento", aoVoltar)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CampoTexto("Nome", f.nome, estado.erros[Campo.NOME]) { viewModel.editar(Campo.NOME, it) }
            CampoTexto("Telefone com DDD", f.telefone, estado.erros[Campo.TELEFONE], KeyboardType.Phone) {
                viewModel.editar(Campo.TELEFONE, it)
            }
            CampoTexto("CEP", f.cep, estado.erros[Campo.CEP], KeyboardType.Number, aoMudar = viewModel::editarCep)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = viewModel::buscarCep, enabled = !estado.buscandoCep) { Text("Buscar CEP") }
                if (estado.buscandoCep) CircularProgressIndicator(Modifier.size(24.dp))
            }
            estado.mensagemCep?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            CampoTexto("Rua", f.logradouro, estado.erros[Campo.LOGRADOURO]) {
                viewModel.editar(Campo.LOGRADOURO, it)
            }
            CampoTexto("Número", f.numero, estado.erros[Campo.NUMERO]) { viewModel.editar(Campo.NUMERO, it) }
            CampoTexto("Complemento (opcional)", f.complemento, null, aoMudar = viewModel::editarComplemento)
            CampoTexto("Bairro", f.bairro, estado.erros[Campo.BAIRRO]) { viewModel.editar(Campo.BAIRRO, it) }
            CampoTexto("Cidade", f.cidade, estado.erros[Campo.CIDADE]) { viewModel.editar(Campo.CIDADE, it) }
            CampoTexto("UF", f.uf, estado.erros[Campo.UF]) { viewModel.editar(Campo.UF, it) }

            Text("Pagamento", style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                FormaPagamento.entries.forEach { forma ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = estado.pagamento == forma,
                                onClick = { viewModel.escolherPagamento(forma) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = estado.pagamento == forma, onClick = null)
                        Text(forma.rotulo, Modifier.padding(start = 8.dp))
                    }
                }
            }

            ResumoValores(itens.sumOf { it.subtotalCentavos })
            estado.erroEnvio?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.finalizar()
                    }
                },
                enabled = !estado.enviando && itens.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estado.enviando) "Enviando..." else "Confirmar pedido")
            }
        }
    }
}

@Composable
private fun CampoTexto(
    rotulo: String,
    valor: String,
    erro: String?,
    teclado: KeyboardType = KeyboardType.Text,
    aoMudar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        isError = erro != null,
        supportingText = erro?.let { mensagem -> { Text(mensagem) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado,
            capitalization = if (teclado == KeyboardType.Text) {
                KeyboardCapitalization.Words
            } else {
                KeyboardCapitalization.None
            }
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
