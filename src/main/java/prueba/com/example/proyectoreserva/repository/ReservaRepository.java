package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.model.ReservaModel;
import prueba.com.example.proyectoreserva.enums.EstadoReserva;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<ReservaModel, Long> {

    List<ReservaModel> findByEstado(EstadoReserva estado);

    Optional<ReservaModel> findByHabitacionIdAndEstado(Long habitacionId, EstadoReserva estado);

    boolean existsByHabitacionIdAndEstado(Long habitacionId, EstadoReserva estado);

    List<ReservaModel> findByClienteTitularNumeroDocumento(String numeroDocumento);

    List<ReservaModel> findByEstadoAndFechaHoraSalidaProgramadaLessThanEqual(EstadoReserva estado, LocalDateTime limite);

    List<ReservaModel> findByFechaHoraEntradaBetween(LocalDateTime inicio, LocalDateTime fin);

    @Query("""
        SELECT r FROM ReservaModel r
        WHERE (:estado IS NULL OR r.estado = :estado)
          AND (
            :buscar IS NULL OR
            LOWER(r.habitacion.numero) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(r.clienteTitular.nombres) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(r.clienteTitular.apellidos) LIKE LOWER(CONCAT('%', :buscar, '%')) OR
            LOWER(r.clienteTitular.numeroDocumento) LIKE LOWER(CONCAT('%', :buscar, '%'))
          )
        """)
    Page<ReservaModel> buscarPaginado(
            @Param("estado") EstadoReserva estado,
            @Param("buscar") String buscar,
            Pageable pageable
    );
}