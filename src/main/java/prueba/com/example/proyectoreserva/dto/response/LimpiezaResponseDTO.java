package prueba.com.example.proyectoreserva.dto.response;
import lombok.Data;
import prueba.com.example.proyectoreserva.enums.EstadoLimpieza;
import java.time.LocalDateTime;

@Data
public class LimpiezaResponseDTO {

    private Long id;
    private String numeroHabitacion;
    private String asignadoA;
    private String finalizadoPor;
    private EstadoLimpieza estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
}
