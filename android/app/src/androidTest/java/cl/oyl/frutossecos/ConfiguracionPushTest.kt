package cl.oyl.frutossecos

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class ConfiguracionPushTest {
    @Test fun firebaseLeeElProyectoDeEstaAplicacion() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        val recurso = contexto.resources.getIdentifier("google_app_id", "string", contexto.packageName)
        assumeTrue("Compilación con google-services.json", recurso != 0)
        val opciones = requireNotNull(FirebaseApp.initializeApp(contexto)).options
        assertEquals(contexto.getString(recurso), opciones.applicationId)
        assertFalse(opciones.projectId.isNullOrBlank())
        assertFalse(opciones.gcmSenderId.isNullOrBlank())
        assertFalse(opciones.apiKey.isNullOrBlank())
    }
}
