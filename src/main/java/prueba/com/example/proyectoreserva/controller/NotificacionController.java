package prueba.com.example.proyectoreserva.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import prueba.com.example.proyectoreserva.dto.response.NotificacionResponseDTO;
import prueba.com.example.proyectoreserva.service.NotificacionService;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {
    private final NotificacionService notificacionService;

    @GetMapping
    public ResponseEntity<List<NotificacionResponseDTO>> listar(Authentication autenticacion) {
        boolean esLimpieza = autenticacion.getAuthorities().stream()
                .anyMatch(permiso -> "ROLE_LIMPIEZA".equals(permiso.getAuthority()));
        return ResponseEntity.ok(notificacionService.listar(esLimpieza));
    }
}
