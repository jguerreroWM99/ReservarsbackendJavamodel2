package prueba.com.example.proyectoreserva.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.request.HabitacionRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.HabitacionResponseDTO;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.service.HabitacionService;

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
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @Valid @RequestBody HabitacionRequestDTO request) {
        if (!"ADMIN".equalsIgnoreCase(rol)) {
            throw new BusinessException("Acceso denegado: solo un ADMIN puede crear habitaciones");
        }
        return new ResponseEntity<>(habitacionService.crear(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HabitacionResponseDTO> actualizar(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @PathVariable Long id,
            @Valid @RequestBody HabitacionRequestDTO request) {
        if (!"ADMIN".equalsIgnoreCase(rol)) {
            throw new BusinessException("Acceso denegado: solo un ADMIN puede modificar tarifas o habitaciones");
        }
        return ResponseEntity.ok(habitacionService.actualizar(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<HabitacionResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam String estado) {
        return ResponseEntity.ok(habitacionService.cambiarEstado(id, estado));
    }
}