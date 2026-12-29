package prueba.com.example.proyectoreserva.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReservaRequestDTO {

    @NotNull(message = "El usuario de recepción es obligatorio")
    private Long usuarioRegistroId;

    @NotNull(message = "Debe seleccionar una habitación")
    private Long habitacionId;

    @NotNull(message = "Los datos del cliente titular son obligatorios")
    @Valid
    private ClienteRequestDTO clienteTitular;

    @Valid
    private ClienteRequestDTO acompanante;

    @NotBlank(message = "La modalidad de estadía es obligatoria")
    private String modalidad; // POR_HORAS, POR_NOCHE

    @Min(value = 1, message = "La cantidad de tiempo debe ser al menos 1")
    private Integer cantidadTiempo;

    @NotBlank(message = "El método de pago es obligatorio")
    private String metodoPago;
}