package prueba.com.example.proyectoreserva.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDTO {

    @NotBlank(message = "Ingrese su usuario")
    private String username;

    @NotBlank(message = "Ingrese su contraseña")
    private String password;
}