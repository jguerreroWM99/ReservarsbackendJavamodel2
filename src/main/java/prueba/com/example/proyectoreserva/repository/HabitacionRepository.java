package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.model.HabitacionModel;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitacionRepository extends JpaRepository<HabitacionModel, Long> {

    Optional<HabitacionModel> findByNumero(String numero);

    List<HabitacionModel> findByEstado(String estado);

    boolean existsByNumero(String numero);
}