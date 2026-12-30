package prueba.com.example.proyectoreserva.model;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import prueba.com.example.proyectoreserva.enums.TipoNotificacion;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notificaciones")
public class NotificacionModel {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private TipoNotificacion tipo;

    @Column(nullable = false)
    private String mensaje;

    @Column(name = "reserva_id")
    private Long reservaId;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
}
