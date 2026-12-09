package prueba.com.example.proyectoreserva.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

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

    @ManyToOne
    @JoinColumn(name = "acompanante_id")
    private ClienteModel acompanante;

    @ManyToOne
    @JoinColumn(name = "habitacion_id", nullable = false)
    private HabitacionModel habitacion;

    @Column(nullable = false, length = 20)
    private String modalidad; // POR_HORAS, POR_NOCHE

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

    @Column(name = "metodo_pago", length = 20)
    private String metodoPago = "EFECTIVO"; // EFECTIVO, YAPE, PLIN, TARJETA

    @Column(nullable = false, length = 20)
    private String estado = "EN_CURSO"; // RESERVADA, EN_CURSO, FINALIZADA, CANCELADA

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }
}