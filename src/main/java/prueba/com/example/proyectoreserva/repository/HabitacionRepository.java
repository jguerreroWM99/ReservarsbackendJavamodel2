package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import prueba.com.example.proyectoreserva.enums.EstadoHabitacion;
import prueba.com.example.proyectoreserva.model.HabitacionModel;
import java.util.List;
import java.util.Optional;

@Repository
public interface HabitacionRepository extends JpaRepository<HabitacionModel, Long> {

    Optional<HabitacionModel> findByNumero(String numero);

    List<HabitacionModel> findByEstado(EstadoHabitacion estado);

    Page<HabitacionModel> findByEstado(EstadoHabitacion estado, Pageable pageable);

    boolean existsByNumero(String numero);

    long countByEstado(EstadoHabitacion estado);

    boolean existsByNumeroAndIdNot(String numero, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM HabitacionModel h WHERE h.id = :id")
    Optional<HabitacionModel> buscarPorIdConBloqueo(@Param("id") Long id);

}