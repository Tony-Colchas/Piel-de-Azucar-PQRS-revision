package co.edu.unal.apolo.persistencia;

import co.edu.unal.apolo.dominio.Mensaje;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/** Acceso a datos de Mensaje. Spring Data genera la implementación. */
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    List<Mensaje> findByPqrsIdOrderByFechaAsc(Long pqrsId);

    /**
     * Mensaje cuyo Message-ID externo coincide, para emparejar una respuesta del cliente con su caso por las
     * cabeceras In-Reply-To / References. Puede devolver vacío si el identificador no corresponde a ninguno.
     */
    Optional<Mensaje> findFirstByIdMensajeExterno(String idMensajeExterno);

    /** Borra todos los mensajes de un caso (borrado definitivo). Los adjuntos se borran antes, aparte. */
    @Modifying
    @Query("delete from Mensaje m where m.pqrs.id = :pqrsId")
    void deleteByPqrsId(Long pqrsId);
}
