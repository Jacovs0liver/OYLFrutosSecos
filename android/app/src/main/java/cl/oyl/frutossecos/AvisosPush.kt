package cl.oyl.frutossecos

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import cl.oyl.frutossecos.data.*
import cl.oyl.frutossecos.data.remote.*
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class AvisosPush : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        getSharedPreferences("ventas", MODE_PRIVATE).edit().putString("token", token).apply()
        val repo = OylRepository(OylDatabase.obtener(this), getSharedPreferences("ventas", MODE_PRIVATE))
        if (repo.usuarioActual()?.notificaciones == true) registrar(repo, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val prefs = getSharedPreferences("ventas", MODE_PRIVATE)
        val repo = OylRepository(OylDatabase.obtener(this), prefs)
        val u = repo.usuarioActual() ?: return
        val receptor = if (u.rol == "Administrador") "admin" else prefs.getString("cliente-${u.id}", null)
        val d = message.data
        if (!u.notificaciones || d["receptor"] != receptor) return
        val aviso = Aviso(usuarioId=u.id, titulo=d["titulo"] ?: return, mensaje=d["mensaje"] ?: return,
                destino=d["destino"] ?: "Avisos")
        android.util.Log.i("OYL", "Mensaje FCM recibido para el perfil activo")
        repo.dao.insertarAviso(aviso)
        mostrar(this, aviso)
    }

    companion object {
        fun mostrar(contexto: Context, aviso: Aviso) {
            val manager = contexto.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel("pedidos", "Pedidos e inventario", NotificationManager.IMPORTANCE_DEFAULT))
            if (Build.VERSION.SDK_INT >= 33 && contexto.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val intent = Intent(contexto, MainActivity::class.java).putExtra("abrirAvisos", true)
            val abrir = PendingIntent.getActivity(contexto, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            manager.notify(aviso.fecha.toInt(), Notification.Builder(contexto,"pedidos")
                .setSmallIcon(R.drawable.ic_oyl).setContentTitle(aviso.titulo).setContentText(aviso.mensaje)
                .setAutoCancel(true).setContentIntent(abrir).build())
        }


        fun registrar(repo: OylRepository, token: String) {
            try { RetrofitInstance.ventas.registrar(repo.sesion(), Token(token)).respuesta() }
            catch (e: Exception) { android.util.Log.w("OYL", "Registro push pendiente") }
        }
    }
}
