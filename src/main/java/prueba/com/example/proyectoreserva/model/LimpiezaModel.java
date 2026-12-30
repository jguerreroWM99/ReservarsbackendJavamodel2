package prueba.com.example.proyectoreserva.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import prueba.com.example.proyectoreserva.enums.EstadoLimpieza;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "limpiezas")
public class LimpiezaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "habitacion_id", nullable = false)
    private HabitacionModel habitacion;

    @ManyToOne
    @JoinColumn(name = "asignado_a_id")
    private UsuarioModel asignadoA;

    @ManyToOne
    @JoinColumn(name = "finalizado_por_id")
    private UsuarioModel finalizadoPor;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private EstadoLimpieza estado = EstadoLimpieza.EN_PROCESO;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;
}
