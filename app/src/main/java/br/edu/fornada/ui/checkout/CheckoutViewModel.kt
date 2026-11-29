package br.edu.fornada.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.fornada.domain.Campo
import br.edu.fornada.domain.FormularioEntrega
import br.edu.fornada.domain.Validadores
import br.edu.fornada.domain.model.DadosEntrega
import br.edu.fornada.domain.model.Endereco
import br.edu.fornada.domain.model.FormaPagamento
import br.edu.fornada.domain.repository.CarrinhoRepository
import br.edu.fornada.domain.repository.CepRepository
import br.edu.fornada.domain.repository.PedidoRepository
import br.edu.fornada.domain.repository.ResultadoCep
import br.edu.fornada.notification.AcompanhamentoPedidos
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckoutEstado(
    val formulario: FormularioEntrega = FormularioEntrega(),
    val pagamento: FormaPagamento = FormaPagamento.PIX,
    val erros: Map<Campo, String> = emptyMap(),
    val buscandoCep: Boolean = false,
    val mensagemCep: String? = null,
    val enviando: Boolean = false,
    val erroEnvio: String? = null,
    val pedidoConcluido: Long? = null
)

class CheckoutViewModel(
    val carrinho: CarrinhoRepository,
    private val pedidos: PedidoRepository,
    private val ceps: CepRepository,
    private val acompanhamento: AcompanhamentoPedidos
) : ViewModel() {

    private val _estado = MutableStateFlow(CheckoutEstado())
    val estado = _estado.asStateFlow()
    private var consultaCep: Job? = null

    fun editar(campo: Campo, valor: String) = _estado.update { s ->
        val f = s.formulario
        val novo = when (campo) {
            Campo.NOME -> f.copy(nome = valor.take(60))
            Campo.TELEFONE -> f.copy(telefone = Validadores.somenteDigitos(valor).take(11))
            Campo.CEP -> f // tratado em editarCep
            Campo.LOGRADOURO -> f.copy(logradouro = valor.take(100))
            Campo.NUMERO -> f.copy(numero = valor.take(10))
            Campo.BAIRRO -> f.copy(bairro = valor.take(60))
            Campo.CIDADE -> f.copy(cidade = valor.take(60))
            Campo.UF -> f.copy(uf = valor.filter(Char::isLetter).take(2).uppercase())
        }
        s.copy(formulario = novo, erros = s.erros - campo)
    }

    fun editarComplemento(valor: String) =
        _estado.update { it.copy(formulario = it.formulario.copy(complemento = valor.take(60))) }

    fun escolherPagamento(forma: FormaPagamento) = _estado.update { it.copy(pagamento = forma) }

    /** Ao completar 8 dígitos, consulta a API automaticamente. */
    fun editarCep(valor: String) {
        val cep = Validadores.somenteDigitos(valor).take(8)
        val anterior = _estado.value.formulario.cep
        if (cep == anterior) return

        consultaCep?.cancel() // descarta a resposta de um CEP que já foi alterado
        _estado.update { s ->
            // Mudou o CEP: o endereço antigo deixa de valer.
            val f = if (anterior.length == 8) {
                s.formulario.copy(cep = cep, logradouro = "", bairro = "", cidade = "", uf = "")
            } else {
                s.formulario.copy(cep = cep)
            }
            s.copy(formulario = f, erros = s.erros - Campo.CEP, buscandoCep = false, mensagemCep = null)
        }
        if (cep.length == 8) buscarCep()
    }

    fun buscarCep() {
        val cep = _estado.value.formulario.cep
        if (!Validadores.cepValido(cep)) {
            _estado.update { it.copy(erros = it.erros + (Campo.CEP to "O CEP deve ter 8 dígitos")) }
            return
        }
        consultaCep?.cancel()
        consultaCep = viewModelScope.launch {
            _estado.update { it.copy(buscandoCep = true, mensagemCep = null) }
            when (val r = ceps.consultar(cep)) {
                is ResultadoCep.Sucesso -> _estado.update { s ->
                    val f = s.formulario
                    s.copy(
                        buscandoCep = false,
                        // CEPs gerais vêm sem rua e bairro: preserva o que foi digitado.
                        formulario = f.copy(
                            logradouro = r.endereco.logradouro.ifBlank { f.logradouro },
                            bairro = r.endereco.bairro.ifBlank { f.bairro },
                            cidade = r.endereco.cidade,
                            uf = r.endereco.uf
                        ),
                        erros = s.erros - setOf(Campo.LOGRADOURO, Campo.BAIRRO, Campo.CIDADE, Campo.UF),
                        mensagemCep = "Endereço encontrado. Confira e informe o número."
                    )
                }
                ResultadoCep.NaoEncontrado -> _estado.update {
                    it.copy(buscandoCep = false, mensagemCep = "CEP não encontrado.")
                }
                ResultadoCep.FalhaDeRede -> _estado.update {
                    it.copy(buscandoCep = false, mensagemCep = "Sem conexão. Preencha o endereço manualmente.")
                }
            }
        }
    }

    fun finalizar() {
        val s = _estado.value
        if (s.enviando) return
        val erros = Validadores.validar(s.formulario)
        if (erros.isNotEmpty()) {
            _estado.update { it.copy(erros = erros, erroEnvio = "Corrija os campos destacados.") }
            return
        }
        _estado.update { it.copy(enviando = true, erroEnvio = null) }
        viewModelScope.launch {
            try {
                val f = s.formulario
                val id = pedidos.finalizar(
                    DadosEntrega(
                        nomeCliente = f.nome.trim(),
                        telefone = f.telefone,
                        endereco = Endereco(
                            f.cep, f.logradouro.trim(), f.bairro.trim(), f.cidade.trim(), f.uf.trim()
                        ),
                        numero = f.numero.trim(),
                        complemento = f.complemento.trim(),
                        pagamento = s.pagamento
                    )
                )
                pedidos.pedidos.value.firstOrNull { it.id == id }?.let(acompanhamento::acompanhar)
                _estado.value = CheckoutEstado(pedidoConcluido = id)
            } catch (e: IllegalStateException) {
                _estado.update { it.copy(enviando = false, erroEnvio = e.message) }
            } catch (e: android.database.SQLException) {
                _estado.update { it.copy(enviando = false, erroEnvio = "Não foi possível gravar o pedido.") }
            }
        }
    }

    fun consumirConclusao() = _estado.update { it.copy(pedidoConcluido = null) }
}
