package prueba.com.example.proyectoreserva.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import prueba.com.example.proyectoreserva.dto.request.ReservaRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.ReservaResponseDTO;
import prueba.com.example.proyectoreserva.service.ReservaService;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    @GetMapping
    public ResponseEntity<List<ReservaResponseDTO>> listarTodas() {
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    @GetMapping("/en-curso")
    public ResponseEntity<List<ReservaResponseDTO>> listarEnCurso() {
        return ResponseEntity.ok(reservaService.listarEnCurso());
    }

    @PostMapping("/ingreso")
    public ResponseEntity<ReservaResponseDTO> registrarIngreso(
            @Valid @RequestBody ReservaRequestDTO request,
            Authentication autenticacion) {
        return new ResponseEntity<>(reservaService.registrarIngreso(request, autenticacion.getName()), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<ReservaResponseDTO> finalizarEstadia(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal montoExtraManual) {
        return ResponseEntity.ok(reservaService.finalizarEstadia(id, montoExtraManual));
    }
    @GetMapping("/paginado")
    public ResponseEntity<PageResponseDTO<ReservaResponseDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String buscar) {
        return ResponseEntity.ok(reservaService.listarPaginado(page, size, estado, buscar));
    }
}