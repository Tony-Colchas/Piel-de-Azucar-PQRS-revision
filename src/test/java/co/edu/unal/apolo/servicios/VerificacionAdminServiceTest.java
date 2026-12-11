package co.edu.unal.apolo.servicios;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import co.edu.unal.apolo.dominio.Usuario;
import co.edu.unal.apolo.persistencia.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class VerificacionAdminServiceTest {

    private static final String CORREO = "paula@pieldeazucar.co";

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder codificadorDeClaves;

    private VerificacionAdminService servicio;

    @BeforeEach
    void preparar() {
        servicio = new VerificacionAdminService(usuarioRepository, codificadorDeClaves);
    }

    private Usuario usuarioConHash() {
        Usuario u = new Usuario();
        u.setCorreo(CORREO);
        u.setContrasenaHash("$2a$hash");
        return u;
    }

    @Test
    void laContrasenaCorrectaPasaSinLanzar() {
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuarioConHash()));
        when(codificadorDeClaves.matches("apolo2026", "$2a$hash")).thenReturn(true);

        assertThatCode(() -> servicio.verificar(CORREO, "apolo2026")).doesNotThrowAnyException();
    }

    @Test
    void laContrasenaIncorrectaSeRechaza() {
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuarioConHash()));
        when(codificadorDeClaves.matches("mala", "$2a$hash")).thenReturn(false);

        assertThatThrownBy(() -> servicio.verificar(CORREO, "mala"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Contraseña incorrecta");
    }

    @Test
    void laContrasenaVaciaSeRechazaSinConsultarElUsuario() {
        assertThatThrownBy(() -> servicio.verificar(CORREO, "  "))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Debes escribir tu contraseña");
    }

    @Test
    void siElUsuarioNoExisteSeRechazaConElMismoMensajeGenerico() {
        lenient().when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.verificar(CORREO, "algo"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Contraseña incorrecta");
    }
}
