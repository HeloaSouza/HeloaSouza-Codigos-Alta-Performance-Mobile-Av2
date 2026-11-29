package br.edu.fornada.domain

enum class Campo { NOME, TELEFONE, CEP, LOGRADOURO, NUMERO, BAIRRO, CIDADE, UF }

data class FormularioEntrega(
    val nome: String = "",
    val telefone: String = "",
    val cep: String = "",
    val logradouro: String = "",
    val numero: String = "",
    val complemento: String = "",
    val bairro: String = "",
    val cidade: String = "",
    val uf: String = ""
)

object Validadores {
    private val UFS = setOf(
        "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
        "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    )

    fun somenteDigitos(texto: String): String = texto.filter { it in '0'..'9' }

    fun cepValido(cep: String): Boolean = cep.length == 8 && cep.all { it in '0'..'9' }

    /** Retorna um mapa campo -> mensagem. Mapa vazio significa formulário válido. */
    fun validar(f: FormularioEntrega): Map<Campo, String> = buildMap {
        if (f.nome.trim().length < 3) put(Campo.NOME, "Informe o nome (mínimo 3 letras)")
        if (somenteDigitos(f.telefone).length !in 10..11) put(Campo.TELEFONE, "Telefone com DDD (10 ou 11 dígitos)")
        if (!cepValido(f.cep)) put(Campo.CEP, "O CEP deve ter 8 dígitos")
        if (f.logradouro.isBlank()) put(Campo.LOGRADOURO, "Informe a rua")
        if (f.numero.isBlank()) put(Campo.NUMERO, "Informe o número ou S/N")
        if (f.bairro.isBlank()) put(Campo.BAIRRO, "Informe o bairro")
        if (f.cidade.isBlank()) put(Campo.CIDADE, "Informe a cidade")
        if (f.uf.trim().uppercase() !in UFS) put(Campo.UF, "UF inválida")
    }
}
