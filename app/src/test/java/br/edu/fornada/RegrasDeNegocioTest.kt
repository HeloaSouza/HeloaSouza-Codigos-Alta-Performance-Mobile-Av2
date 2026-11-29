package br.edu.fornada

import br.edu.fornada.domain.*
import br.edu.fornada.domain.model.StatusPedido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RegrasDeNegocioTest {

    private val valido = FormularioEntrega(
        nome = "Maria Silva", telefone = "85999998888", cep = "60000000",
        logradouro = "Rua A", numero = "10", bairro = "Centro", cidade = "Fortaleza", uf = "CE"
    )

    @Test fun formularioCompletoNaoTemErros() {
        assertTrue(Validadores.validar(valido).isEmpty())
    }

    @Test fun formularioVazioAcusaTodosOsCamposObrigatorios() {
        assertEquals(Campo.entries.toSet(), Validadores.validar(FormularioEntrega()).keys)
    }

    @Test fun recusaCepTelefoneEUfInvalidos() {
        val erros = Validadores.validar(valido.copy(cep = "123", telefone = "999", uf = "XX"))
        assertEquals(setOf(Campo.CEP, Campo.TELEFONE, Campo.UF), erros.keys)
    }

    @Test fun cobraEntregaAbaixoDoLimite() {
        assertEquals(700L, CalculadoraPedido.taxaEntrega(5999))
        assertEquals(6699L, CalculadoraPedido.total(5999))
    }

    @Test fun entregaGratisNoLimiteECarrinhoVazio() {
        assertEquals(0L, CalculadoraPedido.taxaEntrega(6000))
        assertEquals(0L, CalculadoraPedido.total(0))
    }

    @Test fun formataMoeda() {
        assertEquals("R$ 0,05", FormatadorMoeda.formatar(5))
        assertEquals("R$ 12,50", FormatadorMoeda.formatar(1250))
        assertEquals("R$ 1.234.567,89", FormatadorMoeda.formatar(123456789))
    }

    @Test fun statusAvancaComOTempo() {
        assertEquals(StatusPedido.RECEBIDO, LinhaDoTempoPedido.statusApos(-5))
        assertEquals(StatusPedido.RECEBIDO, LinhaDoTempoPedido.statusApos(9))
        assertEquals(StatusPedido.NO_FORNO, LinhaDoTempoPedido.statusApos(10))
        assertEquals(StatusPedido.A_CAMINHO, LinhaDoTempoPedido.statusApos(25))
        assertEquals(StatusPedido.ENTREGUE, LinhaDoTempoPedido.statusApos(999))
    }

    @Test fun buscaIgnoraAcentosEEscapaCuringas() {
        assertEquals("pao frances", TextoBusca.normalizar("  Pão Francês "))
        assertEquals("100\\%\\_", TextoBusca.escaparLike("100%_"))
    }
}
