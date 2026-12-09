package prueba.com.example.proyectoreserva.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import prueba.com.example.proyectoreserva.dto.request.LoginRequestDTO;
import prueba.com.example.proyectoreserva.dto.request.RestablecerPasswordRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.LoginResponseDTO;
import prueba.com.example.proyectoreserva.service.AuthService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/restablecer-password")
    public ResponseEntity restablecerPassword(@RequestBody RestablecerPasswordRequestDTO request) {
        String mensaje = authService.restablecerPassword(request);
        Map<String, String> response = new HashMap<>();
        response.put("mensaje", mensaje);
        return ResponseEntity.ok(response);
    }
}
