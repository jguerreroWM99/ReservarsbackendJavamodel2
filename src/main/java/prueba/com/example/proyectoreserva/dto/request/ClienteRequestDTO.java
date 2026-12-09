package prueba.com.example.proyectoreserva.dto.request;

import lombok.Data;

@Data
public class ClienteRequestDTO {
    private String tipoDocumento;
    private String numeroDocumento;
    private String nombres;
    private String apellidos;
    private String nacionalidad;
    private String telefono;
}