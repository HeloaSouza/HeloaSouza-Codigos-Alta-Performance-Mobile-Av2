package br.edu.fornada.domain

import br.edu.fornada.domain.model.StatusPedido
import java.text.Normalizer

/** Regras puras (sem Android), por isso testáveis com JUnit na própria JVM. */
object CalculadoraPedido {
    const val TAXA_ENTREGA_CENTAVOS = 700L
    const val FRETE_GRATIS_A_PARTIR_CENTAVOS = 6000L
    const val QUANTIDADE_MAXIMA = 20

    fun taxaEntrega(subtotalCentavos: Long): Long = when {
        subtotalCentavos <= 0L -> 0L
        subtotalCentavos >= FRETE_GRATIS_A_PARTIR_CENTAVOS -> 0L
        else -> TAXA_ENTREGA_CENTAVOS
    }

    fun total(subtotalCentavos: Long): Long = subtotalCentavos + taxaEntrega(subtotalCentavos)
}

object FormatadorMoeda {
    /** Formata centavos como "R$ 12,50" sem passar por ponto flutuante. */
    fun formatar(centavos: Long): String {
        val reais = (centavos / 100).toString().reversed().chunked(3).joinToString(".").reversed()
        val resto = (centavos % 100).toString().padStart(2, '0')
        return "R$ $reais,$resto"
    }
}

object LinhaDoTempoPedido {
    /** Etapa em que o pedido deve estar após o tempo decorrido (entrega simulada). */
    fun statusApos(segundos: Long): StatusPedido =
        StatusPedido.entries.lastOrNull { segundos >= it.segundosAposCriacao } ?: StatusPedido.RECEBIDO
}

object TextoBusca {
    private val ACENTOS = Regex("\\p{Mn}+")

    /** "Pão Francês" -> "pao frances", para a busca ignorar acentos e maiúsculas. */
    fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(ACENTOS, "")
            .lowercase()
            .trim()

    /** Escapa os curingas do LIKE para que "%" e "_" sejam tratados como texto. */
    fun escaparLike(texto: String): String =
        texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
