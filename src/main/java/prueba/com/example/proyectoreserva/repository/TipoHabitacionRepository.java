package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import prueba.com.example.proyectoreserva.model.TipoHabitacionModel;
import java.util.List;
import java.util.Optional;

public interface TipoHabitacionRepository extends JpaRepository<TipoHabitacionModel, Long> {
    List<TipoHabitacionModel> findByActivoTrue();
    Optional<TipoHabitacionModel> findByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

}