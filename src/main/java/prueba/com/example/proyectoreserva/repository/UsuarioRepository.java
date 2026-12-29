package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.model.UsuarioModel;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {

    Optional<UsuarioModel> findByUsernameAndActivoTrue(String username);

    Optional<UsuarioModel> findByTipoDocumentoAndNumeroDocumentoAndFechaNacimientoAndEmail(
            String tipoDocumento,
            String numeroDocumento,
            LocalDate fechaNacimiento,
            String email
    );

    boolean existsByNumeroDocumentoAndIdNot(String numeroDocumento, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByUsername(String username);

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByEmail(String email);

    @Query("""
        SELECT u FROM UsuarioModel u
        WHERE (
            :buscar IS NULL OR
            LOWER(u.username) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(u.numeroDocumento) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(u.nombres) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(u.apellidos) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(u.email) LIKE LOWER(CONCAT('%', :buscar, '%'))
        )
        """)
    Page<UsuarioModel> buscarPaginado(
            @Param("buscar") String buscar,
            Pageable pageable
    );
}