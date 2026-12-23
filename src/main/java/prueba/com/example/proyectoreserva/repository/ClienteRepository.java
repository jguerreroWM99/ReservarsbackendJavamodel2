package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.model.ClienteModel;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<ClienteModel, Long> {

    Optional<ClienteModel> findByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumento(String numeroDocumento);

    @Query("""
        SELECT c FROM ClienteModel c
        WHERE (
            :buscar IS NULL OR
            LOWER(c.numeroDocumento) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(c.nombres) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(c.apellidos) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            (c.email IS NOT NULL AND LOWER(c.email) LIKE LOWER(CONCAT('%', :buscar, '%')))
        )
        """)
    Page<ClienteModel> buscarPaginado(
            @Param("buscar") String buscar,
            Pageable pageable
    );
}