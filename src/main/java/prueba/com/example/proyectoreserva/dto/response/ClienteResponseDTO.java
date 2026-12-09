package prueba.com.example.proyectoreserva.dto.response;

import lombok.Data;

@Data
public class ClienteResponseDTO {
    private Long id;
    private String tipoDocumento;
    private String numeroDocumento;
    private String nombres;
    private String apellidos;
    private String nacionalidad;
    private String telefono;
}