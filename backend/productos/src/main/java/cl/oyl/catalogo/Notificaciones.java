package cl.oyl.catalogo;

import java.util.List;
import java.util.Map;
import com.google.auth.oauth2.GoogleCredentials;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

@Component
class Notificaciones {
    private final JdbcClient db;
    private final String proyecto;
    private GoogleCredentials credenciales;
    Notificaciones(JdbcClient db,@Value("${oyl.firebase.project:}") String proyecto) {
        this.db=db;
        this.proyecto=proyecto;
    }
    private synchronized String acceso() throws java.io.IOException {
        if (credenciales==null) credenciales=GoogleCredentials.getApplicationDefault()
                .createScoped(List.of("https://www.googleapis.com/auth/firebase.messaging"));
        credenciales.refreshIfExpired();
        return credenciales.getAccessToken().getTokenValue();
    }

    @TransactionalEventListener
    public void enviar(Comercio.Aviso aviso) {
        if(proyecto.isBlank()) return;
        var tokens=db.sql("SELECT token FROM dispositivos WHERE destinatario=?").param(aviso.destinatario()).query(String.class).list();
        if(tokens.isEmpty()) LoggerFactory.getLogger(getClass()).info("Aviso sin dispositivo registrado");
        for(String token:tokens) {
            try {
                var datos=Map.of("titulo",aviso.titulo(),"mensaje",aviso.mensaje(),"destino",aviso.destino(),
                        "receptor",aviso.destinatario());
                var mensaje=Map.of("token",token,"data",datos,"android",Map.of("priority","high"));
                RestClient.create().post().uri("https://fcm.googleapis.com/v1/projects/{p}/messages:send",proyecto)
                        .header(HttpHeaders.AUTHORIZATION,"Bearer "+acceso())
                        .body(Map.of("message",mensaje)).retrieve().toBodilessEntity();
                LoggerFactory.getLogger(getClass()).info("FCM aceptó el aviso");
            } catch(org.springframework.web.client.RestClientResponseException e) {
                LoggerFactory.getLogger(getClass()).warn("FCM rechazó el envío: HTTP {}", e.getStatusCode().value());
            } catch(Exception e) {
                LoggerFactory.getLogger(getClass()).warn("No se pudo entregar un aviso FCM ({})",e.getClass().getSimpleName());
            }
        }
    }
}
