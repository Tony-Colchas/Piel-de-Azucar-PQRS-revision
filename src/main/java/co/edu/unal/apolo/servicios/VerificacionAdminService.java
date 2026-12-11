package co.edu.unal.apolo.servicios;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import co.edu.unal.apolo.dominio.Usuario;
import co.edu.unal.apolo.persistencia.UsuarioRepository;

/**
 * Verificación de identidad por contraseña para las acciones sensibles del Admin (bloquear operador, delegar un
 * caso, borrar definitivamente un caso y borrar una plantilla). Reutilizable: una acción nueva solo tiene que
 * llamar a {@link #verificar(String, String)} antes de ejecutar su regla, sin repetir la lógica de BCrypt.
 *
 * <p>Compara la contraseña escrita con el hash BCrypt del usuario de la sesión. No revela si el usuario existe o
 * si el fallo fue de la clave: ante cualquier problema lanza {@link ReglaNegocioException} con el mismo mensaje,
 * que el controlador convierte en un aviso en pantalla.
 */
@Service
public class VerificacionAdminService {

    private static final String MENSAJE_FALLO = "Contraseña incorrecta; la acción no se realizó";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificadorDeClaves;

    public VerificacionAdminService(UsuarioRepository usuarioRepository, PasswordEncoder codificadorDeClaves) {
        this.usuarioRepository = usuarioRepository;
        this.codificadorDeClaves = codificadorDeClaves;
    }

    /**
     * Confirma que {@code contrasena} es la del usuario con ese correo (el de la sesión). Lanza
     * {@link ReglaNegocioException} si la clave viene vacía, el usuario no existe o la clave no coincide.
     */
    public void verificar(String correoUsuario, String contrasena) {
        if (!StringUtils.hasText(contrasena)) {
            throw new ReglaNegocioException("Debes escribir tu contraseña para confirmar la acción");
        }
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new ReglaNegocioException(MENSAJE_FALLO));
        if (!codificadorDeClaves.matches(contrasena, usuario.getContrasenaHash())) {
            throw new ReglaNegocioException(MENSAJE_FALLO);
        }
    }
}
