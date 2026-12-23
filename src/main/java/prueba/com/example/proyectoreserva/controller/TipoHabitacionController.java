package prueba.com.example.proyectoreserva.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.request.TipoHabitacionRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.TipoHabitacionResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.TipoHabitacionModel;
import prueba.com.example.proyectoreserva.service.TipoHabitacionService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tipos-habitacion")
@RequiredArgsConstructor
public class TipoHabitacionController {
    private final TipoHabitacionService tipoHabitacionService;

    @GetMapping
    public ResponseEntity<List<TipoHabitacionResponseDTO>> listarActivos() {
        List<TipoHabitacionResponseDTO> lista = tipoHabitacionService.listarActivos()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/todos")
    public ResponseEntity<List<TipoHabitacionResponseDTO>> listarTodos(
            @RequestHeader(value = "X-Rol", required = false) String rol) {
        validarAdmin(rol);
        List<TipoHabitacionResponseDTO> lista = tipoHabitacionService.listarTodos()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<TipoHabitacionResponseDTO> crear(
            @RequestHeader(value = "X-Rol", required = false) String rol,
            @Valid @RequestBody TipoHabitacionRequestDTO request) {
        validarAdmin(rol);
        TipoHabitacionModel creado = tipoHabitacionService.crear(request.getNombre());
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirADTO(creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoHabitacionResponseDTO> actualizar(
            @RequestHeader(value = "X-Rol", required = false) String rol,
            @PathVariable Long id,
            @Valid @RequestBody TipoHabitacionRequestDTO request) {
        validarAdmin(rol);
        boolean activo = request.getActivo() != null ? request.getActivo() : true;
        TipoHabitacionModel actualizado = tipoHabitacionService.actualizar(id, request.getNombre(), activo);
        return ResponseEntity.ok(convertirADTO(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @RequestHeader(value = "X-Rol", required = false) String rol,
            @PathVariable Long id) {
        validarAdmin(rol);
        tipoHabitacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private void validarAdmin(String rol) {
        if (!"ADMIN".equalsIgnoreCase(rol)) {
            throw new BusinessException("Acceso denegado: esta acción es exclusiva para administradores");
        }
    }

    private TipoHabitacionResponseDTO convertirADTO(TipoHabitacionModel model) {
        TipoHabitacionResponseDTO dto = new TipoHabitacionResponseDTO();
        dto.setId(model.getId());
        dto.setNombre(model.getNombre());
        dto.setActivo(model.isActivo());
        return dto;
    }
}
