package prueba.com.example.proyectoreserva.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ClienteRequestDTO {

    @NotBlank(message = "El tipo de documento es obligatorio")
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Pattern(regexp = "^[a-zA-Z0-9]{8,15}$", message = "El documento debe tener entre 8 y 15 caracteres válidos")
    private String numeroDocumento;

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @Pattern(regexp = "^[0-9+\\s-]{7,15}$", message = "Teléfono inválido")
    private String telefono;

    @Email(message = "El correo electrónico no es válido")
    private String email;
}