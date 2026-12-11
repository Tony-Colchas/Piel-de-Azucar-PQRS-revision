package co.edu.unal.apolo.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Marca de que un usuario archivó un caso en SU bandeja. Archivar es por usuario, no un estado global del caso:
 * si un operador archiva un caso resuelto, desaparece solo de su bandeja; el Admin (y la regla de visibilidad
 * por rol) lo sigue viendo. La clave es el par (usuario, caso), así que no se puede archivar dos veces.
 */
@Entity
@Table(name = "caso_archivado")
@IdClass(CasoArchivado.ClaveCasoArchivado.class)
public class CasoArchivado {

    @Id
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Id
    @Column(name = "pqrs_id", nullable = false)
    private Long pqrsId;

    @Column(name = "archivado_en", nullable = false)
    private LocalDateTime archivadoEn;

    protected CasoArchivado() {
    }

    public CasoArchivado(Long usuarioId, Long pqrsId, LocalDateTime archivadoEn) {
        this.usuarioId = usuarioId;
        this.pqrsId = pqrsId;
        this.archivadoEn = archivadoEn;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Long getPqrsId() {
        return pqrsId;
    }

    public LocalDateTime getArchivadoEn() {
        return archivadoEn;
    }

    /** Clave compuesta (usuario, caso) que exige JPA para un {@code @IdClass}. */
    public static class ClaveCasoArchivado implements Serializable {
        private Long usuarioId;
        private Long pqrsId;

        public ClaveCasoArchivado() {
        }

        public ClaveCasoArchivado(Long usuarioId, Long pqrsId) {
            this.usuarioId = usuarioId;
            this.pqrsId = pqrsId;
        }

        @Override
        public boolean equals(Object otro) {
            if (this == otro) {
                return true;
            }
            if (!(otro instanceof ClaveCasoArchivado clave)) {
                return false;
            }
            return Objects.equals(usuarioId, clave.usuarioId) && Objects.equals(pqrsId, clave.pqrsId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(usuarioId, pqrsId);
        }
    }
}
