package prueba.com.example.proyectoreserva.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.enums.EstadoLimpieza;
import prueba.com.example.proyectoreserva.model.LimpiezaModel;

import java.util.List;
import java.util.Optional;

@Repository
public interface LimpiezaRepository  extends JpaRepository<LimpiezaModel, Long> {

    Optional<LimpiezaModel> findByHabitacionIdAndEstado(Long habitacionId, EstadoLimpieza estado);

    List<LimpiezaModel> findByEstado(EstadoLimpieza estado);

}
