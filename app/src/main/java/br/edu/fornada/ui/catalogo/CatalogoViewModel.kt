package br.edu.fornada.ui.catalogo

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.fornada.domain.model.Categoria
import br.edu.fornada.domain.model.FiltroCatalogo
import br.edu.fornada.domain.model.Produto
import br.edu.fornada.domain.repository.ProdutoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ResultadoCatalogo(
    val carregando: Boolean = true,
    val produtos: List<Produto> = emptyList(),
    val erro: String? = null
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogoViewModel(private val repositorio: ProdutoRepository) : ViewModel() {

    private val _filtro = MutableStateFlow(FiltroCatalogo())
    val filtro: StateFlow<FiltroCatalogo> = _filtro.asStateFlow()

    // ALTA PERFORMANCE:
    // debounce  -> espera o usuário parar de digitar antes de consultar o banco;
    // mapLatest -> cancela o resultado da consulta anterior se o filtro mudar.
    val resultado: StateFlow<ResultadoCatalogo> =
        combine(
            _filtro.debounce { if (it.texto.isEmpty()) 0L else 300L },
            repositorio.alteracoes
        ) { filtro, versao -> filtro to versao }
            .mapLatest { (filtro, _) ->
                try {
                    ResultadoCatalogo(carregando = false, produtos = repositorio.buscar(filtro))
                } catch (e: SQLException) {
                    ResultadoCatalogo(carregando = false, erro = "Não foi possível ler o catálogo.")
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResultadoCatalogo())

    fun pesquisar(texto: String) = _filtro.update { it.copy(texto = texto.take(40)) }

    fun filtrarCategoria(categoria: Categoria?) =
        _filtro.update { it.copy(categoria = categoria, somenteFavoritos = false) }

    fun mostrarFavoritos() = _filtro.update { it.copy(categoria = null, somenteFavoritos = true) }

    fun alternarFavorito(produto: Produto) {
        viewModelScope.launch { repositorio.definirFavorito(produto.id, !produto.favorito) }
    }
}
