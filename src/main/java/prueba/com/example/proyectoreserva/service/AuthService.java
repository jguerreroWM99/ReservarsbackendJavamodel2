package prueba.com.example.proyectoreserva.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.request.LoginRequestDTO;
import prueba.com.example.proyectoreserva.dto.request.RestablecerPasswordRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.LoginResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.UsuarioModel;
import prueba.com.example.proyectoreserva.repository.UsuarioRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public LoginResponseDTO login(LoginRequestDTO request) {
        UsuarioModel usuario = usuarioRepository.findByUsernameAndActivoTrue(request.getUsername())
                .orElseThrow(() -> new BusinessException("Usuario o contraseña incorrectos"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new BusinessException("Usuario o contraseña incorrectos");
        }

        return new LoginResponseDTO(
                usuario.getId(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getUsername(),
                usuario.getRol(),
                "Inicio de sesión exitoso",
                tokenService.generar(usuario)
        );
    }

    @Transactional
    public String restablecerPassword(RestablecerPasswordRequestDTO request) {
        UsuarioModel usuario = usuarioRepository
                .findByTipoDocumentoAndNumeroDocumentoAndFechaNacimientoAndEmail(
                        request.getTipoDocumento(),
                        request.getNumeroDocumento(),
                        request.getFechaNacimiento(),
                        request.getEmail()
                )
                .orElseThrow(() -> new BusinessException("Los datos ingresados no coinciden con ningún usuario registrado"));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new BusinessException("La cuenta se encuentra inactiva. Contacte al administrador");
        }

        usuario.setPassword(passwordEncoder.encode(request.getNuevaPassword()));
        usuarioRepository.save(usuario);

        return "Contraseña restablecida correctamente";
    }
}