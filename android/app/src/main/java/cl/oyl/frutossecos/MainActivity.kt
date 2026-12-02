package cl.oyl.frutossecos

import androidx.compose.runtime.collectAsState
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import cl.oyl.frutossecos.ui.OylApp
import cl.oyl.frutossecos.ui.OylViewModel
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = packageName
        enableEdgeToEdge()
        val modelo = ViewModelProvider(this)[OylViewModel::class.java]
        if (com.google.firebase.FirebaseApp.initializeApp(this) != null) {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                getSharedPreferences("ventas", MODE_PRIVATE).edit().putString("token", token).apply()
                modelo.registrarPush()
            }.addOnFailureListener { error ->
                android.util.Log.w("OYL", "Firebase no pudo obtener el token: " + error.javaClass.simpleName)
            }
        }
        if (android.os.Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 20)
        setContent {
            val s = modelo.estado.collectAsState()
            androidx.compose.runtime.LaunchedEffect(s.value.usuario?.id, s.value.usuario?.notificaciones) {
                modelo.registrarPush()
                if (s.value.usuario != null && intent.getBooleanExtra("abrirAvisos", false)) {
                    intent.removeExtra("abrirAvisos")
                    modelo.abrir(cl.oyl.frutossecos.ui.Ruta.Avisos)
                }
            }
            androidx.compose.runtime.LaunchedEffect(s.value.usuario?.id, s.value.usuario?.notificaciones) {
                val usuario = s.value.usuario
                if (usuario != null && usuario.notificaciones && com.google.firebase.FirebaseApp.getApps(this@MainActivity).isEmpty())
                    modelo.escucharAvisos(usuario)
            }
            OylApp(modelo)
        }
    }
}
