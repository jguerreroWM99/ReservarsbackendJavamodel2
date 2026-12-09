package prueba.com.example.proyectoreserva.dto.request;

import lombok.Data;

@Data
public class ReservaRequestDTO {
    private Long usuarioRegistroId;
    private Long habitacionId;

    // Datos del titular
    private ClienteRequestDTO clienteTitular;

    // Datos del acompañante (puede venir null si entra solo)
    private ClienteRequestDTO acompanante;

    private String modalidad; // POR_HORAS, POR_NOCHE
    private Integer cantidadTiempo; // Ej: 3 (horas) o 1 (noche)
    private String metodoPago; // EFECTIVO, YAPE, PLIN, TARJETA
}