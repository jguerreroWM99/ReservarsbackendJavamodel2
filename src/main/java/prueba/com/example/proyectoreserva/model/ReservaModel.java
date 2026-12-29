package prueba.com.example.proyectoreserva.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import org.hibernate.annotations.BatchSize;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import prueba.com.example.proyectoreserva.enums.EstadoReserva;
import prueba.com.example.proyectoreserva.enums.MetodoPago;
import prueba.com.example.proyectoreserva.enums.Modalidad;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Data
@Entity
@Table(name = "reservas")
public class ReservaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioModel usuarioRegistro;

    @ManyToOne
    @JoinColumn(name = "cliente_titular_id", nullable = false)
    private ClienteModel clienteTitular;

    @ManyToMany(fetch = FetchType.EAGER)
    @BatchSize(size = 50)
    @JoinTable(
            name = "reserva_acompanantes",
            joinColumns = @JoinColumn(name = "reserva_id"),
            inverseJoinColumns = @JoinColumn(name = "cliente_id")
    )
    private List<ClienteModel> acompanantes = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "habitacion_id", nullable = false)
    private HabitacionModel habitacion;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Modalidad modalidad;

    @Column(name = "cantidad_tiempo", nullable = false)
    private Integer cantidadTiempo;

    @Column(name = "fecha_hora_entrada", nullable = false)
    private LocalDateTime fechaHoraEntrada;

    @Column(name = "fecha_hora_salida_programada", nullable = false)
    private LocalDateTime fechaHoraSalidaProgramada;

    @Column(name = "fecha_hora_salida_real")
    private LocalDateTime fechaHoraSalidaReal;

    @Column(name = "monto_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoBase;

    @Column(name = "monto_extra", precision = 10, scale = 2)
    private BigDecimal montoExtra = BigDecimal.ZERO;

    @Column(name = "total_pagar", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPagar;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "metodo_pago", length = 20)
    private MetodoPago metodoPago = MetodoPago.EFECTIVO;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private EstadoReserva estado = EstadoReserva.EN_CURSO;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }
}