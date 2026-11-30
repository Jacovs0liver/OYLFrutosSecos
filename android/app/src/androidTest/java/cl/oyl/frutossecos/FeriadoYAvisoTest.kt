package cl.oyl.frutossecos

import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import cl.oyl.frutossecos.data.Aviso
import cl.oyl.frutossecos.data.remote.Feriado
import cl.oyl.frutossecos.ui.screens.FeriadosRetiro
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class FeriadoYAvisoTest {
    @get:Rule val compose = createComposeRule()

    @Test fun retiroMuestraFechaYNombreDeLaRespuesta() {
        compose.setContent { FeriadosRetiro { Feriado("2026-01-01","Año Nuevo") } }
        compose.onNodeWithText("Próximo feriado · 2026-01-01 · Año Nuevo (Nager.Date)").assertIsDisplayed()
    }

    @Test fun androidPublicaElAvisoEnElCanalPedidos() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        val manager = app.getSystemService(NotificationManager::class.java)
        assumeTrue(manager.areNotificationsEnabled())
        val aviso = Aviso(usuarioId=1,titulo="Pedido recibido",mensaje="Prueba de aviso",destino="Pedidos")
        try {
            AvisosPush.mostrar(app,aviso)
            for (intento in 1..25) {
                if (manager.activeNotifications.any { it.id == aviso.fecha.toInt() }) break
                Thread.sleep(100)
            }
            assertTrue(manager.activeNotifications.any { it.id == aviso.fecha.toInt() && it.notification.channelId == "pedidos" })
        } finally { manager.cancel(aviso.fecha.toInt()) }
    }
}
