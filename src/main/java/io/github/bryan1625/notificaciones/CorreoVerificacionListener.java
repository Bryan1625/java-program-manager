package io.github.bryan1625.notificaciones;

import org.jboss.logging.Logger;

import io.github.bryan1625.auth.event.CodigoGeneradoEvent;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class CorreoVerificacionListener {
    private static final Logger LOG = Logger.getLogger(CorreoVerificacionListener.class);
    private final Mailer mailer;

    // Solo se ejecuta si la transacción que lo disparó hizo COMMIT
    void alGenerarCodigo(@Observes(during = TransactionPhase.AFTER_SUCCESS) CodigoGeneradoEvent e) {
        try {
            mailer.send(Mail.withText(e.correo(), "Tu código de verificación",
                    "Hola " + e.nombre() + ",\n\nTu código de verificación es: " + e.codigo()
                    + "\nVence en 15 minutos."));
        } catch (Exception ex) {
            LOG.errorf(ex, "No se pudo enviar el correo de verificación a %s", e.correo());
        }
    }
}
