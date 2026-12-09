package prueba.com.example.proyectoreserva.dto.response;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HabitacionResponseDTO {
    private Long id;
    private String numero;
    private String tipo;
    private BigDecimal precioBloqueHoras;
    private Integer horasBase;
    private BigDecimal precioHoraAdicional;
    private BigDecimal precioNoche;
    private String estado;
}