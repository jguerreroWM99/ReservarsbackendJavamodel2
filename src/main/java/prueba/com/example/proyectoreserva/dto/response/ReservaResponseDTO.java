package prueba.com.example.proyectoreserva.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ReservaResponseDTO {
    private Long id;
    private String numeroHabitacion;
    private String tipoHabitacion;
    private String nombreRecepcionista;

    private ClienteResponseDTO clienteTitular;
    private ClienteResponseDTO acompanante;

    private String modalidad;
    private Integer cantidadTiempo;
    private LocalDateTime fechaHoraEntrada;
    private LocalDateTime fechaHoraSalidaProgramada;
    private LocalDateTime fechaHoraSalidaReal;

    private BigDecimal montoBase;
    private BigDecimal montoExtra;
    private BigDecimal totalPagar;
    private String metodoPago;
    private String estado;
}