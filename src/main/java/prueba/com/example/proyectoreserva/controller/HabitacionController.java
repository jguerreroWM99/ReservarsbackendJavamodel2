package prueba.com.example.proyectoreserva.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.request.HabitacionRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.HabitacionResponseDTO;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import prueba.com.example.proyectoreserva.service.HabitacionService;
import org.springframework.security.core.Authentication;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/habitaciones")
@RequiredArgsConstructor
public class HabitacionController {

    private final HabitacionService habitacionService;

    @GetMapping
    public ResponseEntity<List<HabitacionResponseDTO>> listarTodas() {
        return ResponseEntity.ok(habitacionService.listarTodas());
    }

    @GetMapping("/paginado")
    public ResponseEntity<PageResponseDTO<HabitacionResponseDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(habitacionService.listarPaginado(page, size, estado));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<HabitacionResponseDTO>> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(habitacionService.listarPorEstado(estado));
    }

    @GetMapping("/conteo-estados")
    public ResponseEntity obtenerConteoEstados() {
        return ResponseEntity.ok(habitacionService.obtenerConteoEstados());
    }

    @PostMapping
    public ResponseEntity<HabitacionResponseDTO> crear(
            @Valid @RequestBody HabitacionRequestDTO request) {
        return new ResponseEntity<>(habitacionService.crear(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HabitacionResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody HabitacionRequestDTO request,
            Authentication autenticacion) {
        return ResponseEntity.ok(habitacionService.actualizar(id, request, autenticacion.getName()));
    }


    @PatchMapping("/{id}/estado")
    public ResponseEntity<HabitacionResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            Authentication autenticacion) {
        return ResponseEntity.ok(habitacionService.cambiarEstado(id, estado, autenticacion.getName()));
    }
}