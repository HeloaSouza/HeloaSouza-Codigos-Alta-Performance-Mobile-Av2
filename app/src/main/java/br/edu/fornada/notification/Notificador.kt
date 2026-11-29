package br.edu.fornada.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import br.edu.fornada.MainActivity
import br.edu.fornada.R
import br.edu.fornada.domain.model.StatusPedido

class Notificador(private val context: Context) {

    init {
        // Canais são obrigatórios a partir do Android 8.0.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL,
                context.getString(R.string.canal_pedidos_nome),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.canal_pedidos_descricao) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    fun avisarStatus(pedidoId: Long, status: StatusPedido) {
        // Sem permissão o app continua funcionando, apenas não notifica.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacao = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacao)
            .setContentTitle("Pedido nº $pedidoId")
            .setContentText(status.rotulo)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(pedidoId.toInt(), notificacao)
    }

    private companion object {
        const val CANAL = "status_pedidos"
    }
}
