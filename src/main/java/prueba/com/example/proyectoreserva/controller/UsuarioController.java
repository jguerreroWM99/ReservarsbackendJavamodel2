package prueba.com.example.proyectoreserva.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.request.UsuarioRequestDTO;
import prueba.com.example.proyectoreserva.dto.request.UsuarioUpdateRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.UsuarioResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.service.UsuarioService;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }
    @GetMapping("/paginado")
    public ResponseEntity<PageResponseDTO<UsuarioResponseDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String buscar) {
        return ResponseEntity.ok(usuarioService.listarPaginado(page, size, buscar));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @Valid @RequestBody UsuarioRequestDTO request) {
        validarAdmin(rol);
        return new ResponseEntity<>(usuarioService.crear(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequestDTO request) {
        validarAdmin(rol);
        return ResponseEntity.ok(usuarioService.actualizar(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Void> cambiarEstado(
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol,
            @PathVariable Long id,
            @RequestParam Boolean activo) {
        validarAdmin(rol);
        usuarioService.cambiarEstado(id, activo);
        return ResponseEntity.noContent().build();
    }

    private void validarAdmin(String rol) {
        if (!"ADMIN".equalsIgnoreCase(rol)) {
            throw new BusinessException("Acceso denegado: solo un ADMIN puede gestionar usuarios");
        }
    }
}