package prueba.com.example.proyectoreserva.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.response.ClienteResponseDTO;
import prueba.com.example.proyectoreserva.service.ClienteService;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listarTodos() {
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    @GetMapping("/documento/{numeroDocumento}")
    public ResponseEntity<ClienteResponseDTO> buscarPorDocumento(@PathVariable String numeroDocumento) {
        return ResponseEntity.ok(clienteService.buscarPorDocumento(numeroDocumento));
    }
    @GetMapping("/paginado")
    public ResponseEntity<PageResponseDTO<ClienteResponseDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String buscar) {
        return ResponseEntity.ok(clienteService.listarPaginado(page, size, buscar));
    }
}