package prueba.com.example.proyectoreserva.model;

import jakarta.persistence.*;
import lombok.Data;
@Data
@Entity
@Table(name = "tipos_habitacion")
public class TipoHabitacionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre; // Ej: SIMPLE, MATRIMONIAL, DOBLE, SUITE, TEMATICA

    @Column(nullable = false)
    private boolean activo = true;
}