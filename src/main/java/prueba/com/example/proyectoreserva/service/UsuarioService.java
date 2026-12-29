package prueba.com.example.proyectoreserva.service;
import prueba.com.example.proyectoreserva.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.request.UsuarioRequestDTO;
import prueba.com.example.proyectoreserva.dto.request.UsuarioUpdateRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.UsuarioResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.UsuarioModel;
import prueba.com.example.proyectoreserva.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public UsuarioResponseDTO obtenerPorId(Long id) {
        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        return convertirADTO(usuario);
    }

    @Transactional
    public UsuarioResponseDTO crear(UsuarioRequestDTO request) {
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("El nombre de usuario ya está en uso");
        }
        if (usuarioRepository.existsByNumeroDocumento(request.getNumeroDocumento())) {
            throw new BusinessException("Ya existe un usuario con ese número de documento");
        }
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("El correo electrónico ya está registrado");
        }

        UsuarioModel usuario = new UsuarioModel();
        usuario.setTipoDocumento(request.getTipoDocumento());
        usuario.setNumeroDocumento(request.getNumeroDocumento());
        usuario.setNombres(request.getNombres());
        usuario.setApellidos(request.getApellidos());
        usuario.setFechaNacimiento(request.getFechaNacimiento());
        usuario.setEmail(request.getEmail());
        usuario.setUsername(request.getUsername());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(request.getRol());
        usuario.setActivo(true);

        return convertirADTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponseDTO actualizar(Long id, UsuarioUpdateRequestDTO request) {

        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        if (usuarioRepository.existsByNumeroDocumentoAndIdNot(request.getNumeroDocumento(), id)) {
            throw new BusinessException("Ya existe otro usuario con ese número de documento");
        }
        if (usuarioRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
        throw new BusinessException("El correo electrónico ya está registrado por otro usuario");
    }

        usuario.setTipoDocumento(request.getTipoDocumento());
        usuario.setNumeroDocumento(request.getNumeroDocumento());
        usuario.setNombres(request.getNombres());
        usuario.setApellidos(request.getApellidos());
        usuario.setFechaNacimiento(request.getFechaNacimiento());
        usuario.setEmail(request.getEmail());
        usuario.setRol(request.getRol());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return convertirADTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public void cambiarEstado(Long id, Boolean activo) {
        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " +
                        id));
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);
    }

    private UsuarioResponseDTO convertirADTO(UsuarioModel model) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(model.getId());
        dto.setTipoDocumento(model.getTipoDocumento());
        dto.setNumeroDocumento(model.getNumeroDocumento());
        dto.setNombres(model.getNombres());
        dto.setApellidos(model.getApellidos());
        dto.setFechaNacimiento(model.getFechaNacimiento());
        dto.setEmail(model.getEmail());
        dto.setUsername(model.getUsername());
        dto.setRol(model.getRol());
        dto.setActivo(model.getActivo());
        return dto;
    }
    public PageResponseDTO<UsuarioResponseDTO> listarPaginado(int page, int size, String buscar) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        String buscarFiltro = (buscar != null && !buscar.isBlank()) ? buscar.trim() : null;

        Page<UsuarioModel> resultado = usuarioRepository.buscarPaginado(buscarFiltro, pageable);
        return PageResponseDTO.from(resultado.map(this::convertirADTO));
    }
}