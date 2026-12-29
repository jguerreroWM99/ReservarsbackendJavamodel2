package prueba.com.example.proyectoreserva.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import prueba.com.example.proyectoreserva.enums.EstadoReserva;
import prueba.com.example.proyectoreserva.enums.MetodoPago;
import prueba.com.example.proyectoreserva.enums.Modalidad;

@Data
public class ReservaResponseDTO {
    private Long id;
    private String numeroHabitacion;
    private String tipoHabitacion;
    private String nombreRecepcionista;

    private ClienteResponseDTO clienteTitular;
    private List<ClienteResponseDTO> acompanantes;

    private Modalidad modalidad;
    private Integer cantidadTiempo;
    private LocalDateTime fechaHoraEntrada;
    private LocalDateTime fechaHoraSalidaProgramada;
    private LocalDateTime fechaHoraSalidaReal;

    private BigDecimal montoBase;
    private BigDecimal montoExtra;
    private BigDecimal totalPagar;
    private MetodoPago metodoPago;
    private EstadoReserva estado;
}