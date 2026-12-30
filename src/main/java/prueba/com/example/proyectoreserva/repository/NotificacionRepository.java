package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.enums.TipoNotificacion;
import prueba.com.example.proyectoreserva.model.NotificacionModel;
import java.util.Collection;
import java.util.List;


@Repository
public interface NotificacionRepository  extends JpaRepository<NotificacionModel, Long>{

    List<NotificacionModel> findTop20ByTipoInOrderByIdDesc(Collection<TipoNotificacion> tipos);

    boolean existsByReservaIdAndTipo(Long reservaId, TipoNotificacion tipo);

}
