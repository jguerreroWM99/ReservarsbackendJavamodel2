package prueba.com.example.proyectoreserva.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import prueba.com.example.proyectoreserva.enums.EstadoHabitacion;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Data
@Entity
@Table(name = "habitaciones")
public class HabitacionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String numero;

    @Column(nullable = false, length = 50)
    private String tipo; // Simple, Matrimonial, Doble, Suite

    @Column(name = "precio_bloque_horas", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioBloqueHoras = new BigDecimal("30.00");

    @Column(name = "horas_base", nullable = false)
    private Integer horasBase = 3;

    @Column(name = "precio_hora_adicional", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioHoraAdicional = new BigDecimal("10.00");

    @Column(name = "precio_noche", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioNoche = new BigDecimal("100.00");

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private EstadoHabitacion estado = EstadoHabitacion.DISPONIBLE;
}