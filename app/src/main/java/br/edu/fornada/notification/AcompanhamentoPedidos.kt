package br.edu.fornada.notification

import br.edu.fornada.domain.LinhaDoTempoPedido
import br.edu.fornada.domain.model.Pedido
import br.edu.fornada.domain.model.StatusPedido
import br.edu.fornada.domain.repository.PedidoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Tarefa em segundo plano que SIMULA o andamento da entrega.
 * Usa o escopo da aplicação, então continua ao trocar de tela ou minimizar o app.
 * Se o Android encerrar o processo, ela é retomada na próxima abertura,
 * calculando a etapa pelo horário de criação gravado no SQLite.
 */
class AcompanhamentoPedidos(
    private val escopo: CoroutineScope,
    private val pedidos: PedidoRepository,
    private val notificador: Notificador
) {
    private val emAndamento: MutableSet<Long> = ConcurrentHashMap.newKeySet()

    fun retomarPendentes() {
        escopo.launch {
            pedidos.recarregar()
            pedidos.pedidos.value
                .filter { it.status != StatusPedido.ENTREGUE }
                .forEach(::acompanhar)
        }
    }

    fun acompanhar(pedido: Pedido) {
        if (!emAndamento.add(pedido.id)) return // já existe uma coroutine para ele

        escopo.launch {
            try {
                // Etapas que venceram com o app fechado são aplicadas sem notificar uma a uma.
                var atual = pedido.status
                val vencido = LinhaDoTempoPedido.statusApos(segundosDesde(pedido.criadoEm))
                if (vencido > atual) {
                    atual = vencido
                    pedidos.atualizarStatus(pedido.id, atual)
                }

                for (proximo in StatusPedido.entries.filter { it > atual }) {
                    val espera = proximo.segundosAposCriacao - segundosDesde(pedido.criadoEm)
                    // delay() suspende a coroutine sem prender nenhuma thread.
                    delay(espera.coerceIn(0, proximo.segundosAposCriacao) * 1000)
                    pedidos.atualizarStatus(pedido.id, proximo)
                    notificador.avisarStatus(pedido.id, proximo)
                }
            } finally {
                emAndamento.remove(pedido.id)
            }
        }
    }

    private fun segundosDesde(instante: Long) = (System.currentTimeMillis() - instante) / 1000
}
