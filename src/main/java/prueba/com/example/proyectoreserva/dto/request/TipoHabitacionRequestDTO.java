package prueba.com.example.proyectoreserva.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TipoHabitacionRequestDTO {

    @NotBlank(message = "El nombre del tipo de habitación es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    private String nombre;

    private Boolean activo = true;
}
