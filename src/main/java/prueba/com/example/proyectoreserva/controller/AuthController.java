package prueba.com.example.proyectoreserva.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.request.LoginRequestDTO;
import prueba.com.example.proyectoreserva.dto.request.RestablecerPasswordRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.LoginResponseDTO;
import prueba.com.example.proyectoreserva.service.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/restablecer-password")
    public ResponseEntity<?> restablecerPassword(@Valid @RequestBody RestablecerPasswordRequestDTO request) {
        authService.restablecerPassword(request);
        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente"));
    }
}