package prueba.com.example.proyectoreserva.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import prueba.com.example.proyectoreserva.enums.MetodoPago;
import prueba.com.example.proyectoreserva.enums.Modalidad;
import java.util.List;

@Data
public class ReservaRequestDTO {

    @NotNull(message = "El usuario de recepción es obligatorio")
    private Long usuarioRegistroId;

    @NotNull(message = "Debe seleccionar una habitación")
    private Long habitacionId;

    @NotNull(message = "Los datos del cliente titular son obligatorios")
    @Valid
    private ClienteRequestDTO clienteTitular;

    private List<@Valid @NotNull(message = "Los datos del acompañante son obligatorios") ClienteRequestDTO> acompanantes;

    @NotNull(message = "La modalidad de estadía es obligatoria")
    private Modalidad modalidad;

    @Min(value = 1, message = "La cantidad de tiempo debe ser al menos 1")
    private Integer cantidadTiempo;

    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPago metodoPago;
}