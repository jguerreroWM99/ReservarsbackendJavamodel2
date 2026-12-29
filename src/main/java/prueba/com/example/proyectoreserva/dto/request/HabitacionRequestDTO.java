package prueba.com.example.proyectoreserva.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import prueba.com.example.proyectoreserva.enums.EstadoHabitacion;

@Data
public class HabitacionRequestDTO {

    @NotBlank(message = "El número de habitación es obligatorio")
    private String numero;

    @NotBlank(message = "El tipo de habitación es obligatorio")
    private String tipo;

    @NotNull(message = "El precio por bloque de horas es obligatorio")
    @Positive(message = "El precio por bloque de horas debe ser mayor a 0")
    private BigDecimal precioBloqueHoras;

    @NotNull(message = "Las horas base son obligatorias")
    @Min(value = 1, message = "Las horas base deben ser al menos 1")
    private Integer horasBase;

    @NotNull(message = "El precio por hora adicional es obligatorio")
    @PositiveOrZero(message = "El precio por hora adicional no puede ser negativo")
    private BigDecimal precioHoraAdicional;

    @NotNull(message = "El precio por noche es obligatorio")
    @Positive(message = "El precio por noche debe ser mayor a 0")
    private BigDecimal precioNoche;

    private EstadoHabitacion estado;
}