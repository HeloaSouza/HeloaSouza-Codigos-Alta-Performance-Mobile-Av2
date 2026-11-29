package br.edu.fornada.domain.model

/*
 * Modelos de domínio: Kotlin puro, sem dependência de Android.
 * Valores monetários são guardados em CENTAVOS (Long) para evitar
 * erros de arredondamento de Float/Double.
 */

enum class Categoria(val rotulo: String) {
    PAES("Pães"),
    DOCES("Doces"),
    SALGADOS("Salgados"),
    BEBIDAS("Bebidas")
}

data class Produto(
    val id: Long,
    val nome: String,
    val descricao: String,
    val categoria: Categoria,
    val precoCentavos: Long,
    val emoji: String,
    val favorito: Boolean
)

data class FiltroCatalogo(
    val texto: String = "",
    val categoria: Categoria? = null,
    val somenteFavoritos: Boolean = false
)

data class ItemCarrinho(
    val produtoId: Long,
    val nome: String,
    val emoji: String,
    val precoCentavos: Long,
    val quantidade: Int
) {
    val subtotalCentavos: Long get() = precoCentavos * quantidade
}

enum class FormaPagamento(val rotulo: String) {
    PIX("Pix"),
    CARTAO("Cartão na entrega"),
    DINHEIRO("Dinheiro")
}

enum class StatusPedido(val rotulo: String, val segundosAposCriacao: Long) {
    RECEBIDO("Pedido recebido", 0),
    NO_FORNO("No forno", 10),
    A_CAMINHO("Saiu para entrega", 25),
    ENTREGUE("Entregue", 45)
}

data class Endereco(
    val cep: String,
    val logradouro: String,
    val bairro: String,
    val cidade: String,
    val uf: String
)

data class DadosEntrega(
    val nomeCliente: String,
    val telefone: String,
    val endereco: Endereco,
    val numero: String,
    val complemento: String,
    val pagamento: FormaPagamento
)

data class ItemPedido(
    val nome: String,
    val precoCentavos: Long,
    val quantidade: Int
)

data class Pedido(
    val id: Long,
    val criadoEm: Long,
    val status: StatusPedido,
    val nomeCliente: String,
    val enderecoCompleto: String,
    val pagamento: FormaPagamento,
    val taxaEntregaCentavos: Long,
    val totalCentavos: Long,
    val itens: List<ItemPedido>
)
