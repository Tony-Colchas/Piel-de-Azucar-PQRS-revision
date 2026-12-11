package co.edu.unal.apolo.servicios;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import co.edu.unal.apolo.persistencia.AdjuntoRepository;
import co.edu.unal.apolo.persistencia.PlantillaRespuestaRepository;

/** Eliminar una plantilla contra el esquema real: la restricción ck_adjunto_dueno no permite dejar adjuntos sin dueño. */
@DataJpaTest
@Import({PlantillaService.class, VerificacionAdminService.class,
        PlantillaServicePersistenciaTest.ConfiguracionClave.class})
class PlantillaServicePersistenciaTest {

    private static final String ADMIN = "paula@pieldeazucar.co";
    private static final String CLAVE = "apolo2026";

    @org.springframework.boot.test.context.TestConfiguration
    static class ConfiguracionClave {
        @Bean
        PasswordEncoder codificadorDeClaves() {
            return new BCryptPasswordEncoder();
        }
    }

    @Autowired private PlantillaService plantillaService;
    @Autowired private PlantillaRespuestaRepository plantillaRepository;
    @Autowired private AdjuntoRepository adjuntoRepository;

    @Test
    void eliminaUnaPlantillaConAdjuntosSinViolarLasRestricciones() {
        // La plantilla semilla 2 ("Modo de uso") tiene un adjunto.
        assertThat(adjuntoRepository.findByPlantillaId(2L)).isNotEmpty();

        plantillaService.eliminar(2L, ADMIN, CLAVE);
        plantillaRepository.flush();

        assertThat(plantillaRepository.existsById(2L)).isFalse();
        assertThat(adjuntoRepository.findByPlantillaId(2L)).isEmpty();
    }
}
