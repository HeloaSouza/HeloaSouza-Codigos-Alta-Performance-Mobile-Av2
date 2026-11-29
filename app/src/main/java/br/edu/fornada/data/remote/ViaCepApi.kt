package br.edu.fornada.data.remote

import br.edu.fornada.domain.model.Endereco
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Cliente REST da API pública ViaCEP (https://viacep.com.br).
 * Função BLOQUEANTE: deve ser chamada fora da thread principal
 * (o CepRepositoryImpl faz isso com Dispatchers.IO).
 */
class ViaCepApi {

    /** Retorna null se o CEP não existir. Lança IOException ou JSONException em caso de falha. */
    fun buscar(cep: String): Endereco? {
        val conexao = URL("https://viacep.com.br/ws/$cep/json/").openConnection() as HttpURLConnection
        try {
            conexao.requestMethod = "GET"
            conexao.connectTimeout = TEMPO_LIMITE_MS
            conexao.readTimeout = TEMPO_LIMITE_MS
            conexao.setRequestProperty("Accept", "application/json")

            val codigo = conexao.responseCode
            if (codigo != HttpURLConnection.HTTP_OK) throw IOException("Resposta HTTP $codigo")

            val corpo = conexao.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(corpo)
            // CEP bem formado, mas inexistente: a API responde 200 com o campo "erro".
            if (json.has("erro")) return null

            return Endereco(
                cep = cep,
                logradouro = json.optString("logradouro"),
                bairro = json.optString("bairro"),
                cidade = json.optString("localidade"),
                uf = json.optString("uf")
            )
        } finally {
            conexao.disconnect()
        }
    }

    private companion object {
        const val TEMPO_LIMITE_MS = 8_000
    }
}
