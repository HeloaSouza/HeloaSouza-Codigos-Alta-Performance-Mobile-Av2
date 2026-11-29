package br.edu.fornada

import android.app.Application
import br.edu.fornada.di.AppContainer
import kotlinx.coroutines.launch

class FornadaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.escopoApp.launch { container.carrinho.recarregar() }
        container.acompanhamento.retomarPendentes()
    }
}
