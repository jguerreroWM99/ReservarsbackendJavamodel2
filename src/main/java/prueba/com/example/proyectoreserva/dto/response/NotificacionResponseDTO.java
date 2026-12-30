package prueba.com.example.proyectoreserva.dto.response;
import prueba.com.example.proyectoreserva.enums.TipoNotificacion;

import java.time.LocalDateTime;

public record NotificacionResponseDTO(
        Long id,
        TipoNotificacion tipo,
        String mensaje,
        LocalDateTime fechaCreacion
) {
}