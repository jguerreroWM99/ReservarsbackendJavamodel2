package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.model.ReservaModel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<ReservaModel, Long> {

    List<ReservaModel> findByEstado(String estado);

    Optional<ReservaModel> findByHabitacionIdAndEstado(Long habitacionId, String estado);

    List<ReservaModel> findByClienteTitularNumeroDocumento(String numeroDocumento);

    List<ReservaModel> findByFechaHoraEntradaBetween(LocalDateTime inicio, LocalDateTime fin);
}