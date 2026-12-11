package co.edu.unal.apolo.persistencia;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import co.edu.unal.apolo.dominio.CasoArchivado;

/** Acceso a datos de los casos archivados por usuario (archivar es por bandeja). */
public interface CasoArchivadoRepository
        extends JpaRepository<CasoArchivado, CasoArchivado.ClaveCasoArchivado> {

    boolean existsByUsuarioIdAndPqrsId(Long usuarioId, Long pqrsId);

    /** Ids de los casos que un usuario tiene archivados; alimenta el filtro de la bandeja. */
    @Query("select c.pqrsId from CasoArchivado c where c.usuarioId = :usuarioId")
    List<Long> idsArchivadosPor(Long usuarioId);

    @Modifying
    @Query("delete from CasoArchivado c where c.usuarioId = :usuarioId and c.pqrsId = :pqrsId")
    void desarchivar(Long usuarioId, Long pqrsId);

    /** Borra el archivado de un caso para todos los usuarios (al borrarlo definitivamente). */
    @Modifying
    @Query("delete from CasoArchivado c where c.pqrsId = :pqrsId")
    void deleteByPqrsId(Long pqrsId);
}
