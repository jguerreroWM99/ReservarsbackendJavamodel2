package prueba.com.example.proyectoreserva.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.response.NotificacionResponseDTO;
import prueba.com.example.proyectoreserva.enums.EstadoReserva;
import prueba.com.example.proyectoreserva.enums.TipoNotificacion;
import prueba.com.example.proyectoreserva.model.HabitacionModel;
import prueba.com.example.proyectoreserva.model.NotificacionModel;
import prueba.com.example.proyectoreserva.model.ReservaModel;
import prueba.com.example.proyectoreserva.repository.NotificacionRepository;
import prueba.com.example.proyectoreserva.repository.ReservaRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {
    private static final int MINUTOS_AVISO = 10;

    private static final List<TipoNotificacion> PARA_LIMPIEZA =
            List.of(TipoNotificacion.HABITACION_POR_LIMPIAR);

    private static final List<TipoNotificacion> PARA_RECEPCION = List.of(
            TipoNotificacion.HABITACION_DISPONIBLE,
            TipoNotificacion.TIEMPO_POR_TERMINAR,
            TipoNotificacion.TIEMPO_TERMINADO);

    private final NotificacionRepository notificacionRepository;
    private final ReservaRepository reservaRepository;

    public List<NotificacionResponseDTO> listar(boolean esLimpieza) {
        return notificacionRepository
                .findTop20ByTipoInOrderByIdDesc(esLimpieza ? PARA_LIMPIEZA : PARA_RECEPCION)
                .stream()
                .map(n -> new NotificacionResponseDTO(n.getId(), n.getTipo(), n.getMensaje(), n.getFechaCreacion()))
                .toList();
    }

    public void avisarPorLimpiar(HabitacionModel habitacion) {
        guardar(TipoNotificacion.HABITACION_POR_LIMPIAR,
                "Habitación " + habitacion.getNumero() + " lista para limpiar", null);
    }

    public void avisarDisponible(HabitacionModel habitacion) {
        guardar(TipoNotificacion.HABITACION_DISPONIBLE,
                "Habitación " + habitacion.getNumero() + " limpia y disponible", null);
    }
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void revisarTiempos() {
        LocalDateTime ahora = LocalDateTime.now();
        List<ReservaModel> reservas = reservaRepository.findByEstadoAndFechaHoraSalidaProgramadaLessThanEqual(
                EstadoReserva.EN_CURSO, ahora.plusMinutes(MINUTOS_AVISO));

        for (ReservaModel reserva : reservas) {
            boolean terminado = !reserva.getFechaHoraSalidaProgramada().isAfter(ahora);
            TipoNotificacion tipo = terminado
                    ? TipoNotificacion.TIEMPO_TERMINADO
                    : TipoNotificacion.TIEMPO_POR_TERMINAR;

            if (!notificacionRepository.existsByReservaIdAndTipo(reserva.getId(), tipo)) {
                String numero = reserva.getHabitacion().getNumero();
                guardar(tipo, terminado
                        ? "Habitación " + numero + ": terminó su tiempo"
                        : "Habitación " + numero + ": quedan " + MINUTOS_AVISO + " minutos o menos", reserva.getId());
            }
        }
    }

    private void guardar(TipoNotificacion tipo, String mensaje, Long reservaId) {
        NotificacionModel notificacion = new NotificacionModel();
        notificacion.setTipo(tipo);
        notificacion.setMensaje(mensaje);
        notificacion.setReservaId(reservaId);
        notificacion.setFechaCreacion(LocalDateTime.now());
        notificacionRepository.save(notificacion);
    }
}
