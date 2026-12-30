package prueba.com.example.proyectoreserva.dto.response;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LimpiezaPendienteResponseDTO {
    private Long habitacionId;
    private String numeroHabitacion;
    private String tipoHabitacion;
    private String asignadoA;
    private LocalDateTime fechaInicio;
}
