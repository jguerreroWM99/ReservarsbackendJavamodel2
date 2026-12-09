package prueba.com.example.proyectoreserva.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.request.ReservaRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.ReservaResponseDTO;
import prueba.com.example.proyectoreserva.service.ReservaService;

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
    public ResponseEntity<ReservaResponseDTO> registrarIngreso(@RequestBody ReservaRequestDTO request) {
        return new ResponseEntity<>(reservaService.registrarIngreso(request), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<ReservaResponseDTO> finalizarEstadia(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal montoExtraManual) {
        return ResponseEntity.ok(reservaService.finalizarEstadia(id, montoExtraManual));
    }
}