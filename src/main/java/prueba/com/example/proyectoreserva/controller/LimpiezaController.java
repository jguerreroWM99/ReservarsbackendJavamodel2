package prueba.com.example.proyectoreserva.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.response.LimpiezaPendienteResponseDTO;
import prueba.com.example.proyectoreserva.dto.response.LimpiezaResponseDTO;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import prueba.com.example.proyectoreserva.service.LimpiezaService;

import java.util.List;

@RestController
@RequestMapping("/api/limpiezas")
@RequiredArgsConstructor
public class LimpiezaController {
    private final LimpiezaService limpiezaService;

    @GetMapping("/pendientes")
    public ResponseEntity<List<LimpiezaPendienteResponseDTO>> listarPendientes() {
        return ResponseEntity.ok(limpiezaService.listarPendientes());
    }

    @PatchMapping("/habitaciones/{habitacionId}/tomar")
    public ResponseEntity<LimpiezaPendienteResponseDTO> tomar(
            @PathVariable Long habitacionId,
            Authentication autenticacion) {
        return ResponseEntity.ok(limpiezaService.tomar(habitacionId, autenticacion.getName()));
    }

    @PatchMapping("/habitaciones/{habitacionId}/terminar")
    public ResponseEntity<Void> terminar(
            @PathVariable Long habitacionId,
            Authentication autenticacion) {
        limpiezaService.terminar(habitacionId, autenticacion.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/historial")
    public ResponseEntity<PageResponseDTO<LimpiezaResponseDTO>> historial(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(limpiezaService.historial(page, size));
    }
}
