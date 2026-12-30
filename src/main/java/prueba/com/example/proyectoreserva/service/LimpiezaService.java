package prueba.com.example.proyectoreserva.service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.response.LimpiezaPendienteResponseDTO;
import prueba.com.example.proyectoreserva.dto.response.LimpiezaResponseDTO;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import prueba.com.example.proyectoreserva.enums.EstadoHabitacion;
import prueba.com.example.proyectoreserva.enums.EstadoLimpieza;
import prueba.com.example.proyectoreserva.enums.Rol;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.exception.ResourceNotFoundException;
import prueba.com.example.proyectoreserva.model.HabitacionModel;
import prueba.com.example.proyectoreserva.model.LimpiezaModel;
import prueba.com.example.proyectoreserva.model.UsuarioModel;
import prueba.com.example.proyectoreserva.repository.HabitacionRepository;
import prueba.com.example.proyectoreserva.repository.LimpiezaRepository;
import prueba.com.example.proyectoreserva.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LimpiezaService {


    private final LimpiezaRepository limpiezaRepository;
    private final HabitacionRepository habitacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;

    public List<LimpiezaPendienteResponseDTO> listarPendientes() {
        Map<Long, LimpiezaModel> enProceso = new HashMap<>();
        for (LimpiezaModel limpieza : limpiezaRepository.findByEstado(EstadoLimpieza.EN_PROCESO)) {
            enProceso.put(limpieza.getHabitacion().getId(), limpieza);
        }
        return habitacionRepository.findByEstado(EstadoHabitacion.LIMPIEZA).stream()
                .map(habitacion -> convertirPendiente(habitacion, enProceso.get(habitacion.getId())))
                .toList();
    }

    @Transactional
    public LimpiezaPendienteResponseDTO tomar(Long habitacionId, String username) {
        HabitacionModel habitacion = buscarEnLimpieza(habitacionId);
        UsuarioModel usuario = buscarUsuario(username);

        LimpiezaModel limpieza = buscarEnProceso(habitacionId);
        if (limpieza != null && !limpieza.getAsignadoA().getId().equals(usuario.getId())) {
            throw new BusinessException("La habitación " + habitacion.getNumero()
                    + " ya la tomó " + nombre(limpieza.getAsignadoA()));
        }
        if (limpieza == null) {
            limpieza = new LimpiezaModel();
            limpieza.setHabitacion(habitacion);
            limpieza.setAsignadoA(usuario);
            limpieza.setFechaInicio(LocalDateTime.now());
            limpiezaRepository.save(limpieza);
        }
        return convertirPendiente(habitacion, limpieza);
    }

    @Transactional
    public void terminar(Long habitacionId, String username) {
        HabitacionModel habitacion = buscarEnLimpieza(habitacionId);
        UsuarioModel usuario = buscarUsuario(username);

        if (usuario.getRol() == Rol.LIMPIEZA) {
            LimpiezaModel limpieza = buscarEnProceso(habitacionId);
            if (limpieza == null || !limpieza.getAsignadoA().getId().equals(usuario.getId())) {
                throw new BusinessException("Primero debe tomar la habitación " + habitacion.getNumero());
            }
        }
        registrarSalida(habitacion, EstadoHabitacion.DISPONIBLE, username);
        habitacion.setEstado(EstadoHabitacion.DISPONIBLE);
        habitacionRepository.save(habitacion);
    }

    // Se llama cada vez que una habitación deja el estado LIMPIEZA.
    @Transactional
    public void registrarSalida(HabitacionModel habitacion, EstadoHabitacion nuevoEstado, String username) {
        boolean terminada = nuevoEstado == EstadoHabitacion.DISPONIBLE;
        LimpiezaModel limpieza = buscarEnProceso(habitacion.getId());
        if (limpieza == null) {
            if (!terminada) {
                return;
            }
            limpieza = new LimpiezaModel();
            limpieza.setHabitacion(habitacion);
        }
        limpieza.setEstado(terminada ? EstadoLimpieza.TERMINADA : EstadoLimpieza.INTERRUMPIDA);
        limpieza.setFinalizadoPor(buscarUsuario(username));
        limpieza.setFechaFin(LocalDateTime.now());
        limpiezaRepository.save(limpieza);
        if (terminada) {
            notificacionService.avisarDisponible(habitacion);
        }
    }

    public PageResponseDTO<LimpiezaResponseDTO> historial(int page, int size) {
        return PageResponseDTO.from(limpiezaRepository
                .findAll(PageRequest.of(page, size, Sort.by("id").descending()))
                .map(this::convertirADTO));
    }

    private HabitacionModel buscarEnLimpieza(Long habitacionId) {
        HabitacionModel habitacion = habitacionRepository.buscarPorIdConBloqueo(habitacionId)
                .orElseThrow(() -> new ResourceNotFoundException("Habitación no encontrada"));
        if (habitacion.getEstado() != EstadoHabitacion.LIMPIEZA) {
            throw new BusinessException("La habitación " + habitacion.getNumero() + " no está en limpieza");
        }
        return habitacion;
    }

    private LimpiezaModel buscarEnProceso(Long habitacionId) {
        return limpiezaRepository.findByHabitacionIdAndEstado(habitacionId, EstadoLimpieza.EN_PROCESO).orElse(null);
    }

    private UsuarioModel buscarUsuario(String username) {
        return usuarioRepository.findByUsernameAndActivoTrue(username)
                .orElseThrow(() -> new BusinessException("Usuario no válido"));
    }

    private String nombre(UsuarioModel usuario) {
        return usuario == null ? null : usuario.getNombres() + " " + usuario.getApellidos();
    }

    private LimpiezaPendienteResponseDTO convertirPendiente(HabitacionModel habitacion, LimpiezaModel limpieza) {
        LimpiezaPendienteResponseDTO dto = new LimpiezaPendienteResponseDTO();
        dto.setHabitacionId(habitacion.getId());
        dto.setNumeroHabitacion(habitacion.getNumero());
        dto.setTipoHabitacion(habitacion.getTipo());
        if (limpieza != null) {
            dto.setAsignadoA(nombre(limpieza.getAsignadoA()));
            dto.setFechaInicio(limpieza.getFechaInicio());
        }
        return dto;
    }

    private LimpiezaResponseDTO convertirADTO(LimpiezaModel limpieza) {
        LimpiezaResponseDTO dto = new LimpiezaResponseDTO();
        dto.setId(limpieza.getId());
        dto.setNumeroHabitacion(limpieza.getHabitacion().getNumero());
        dto.setAsignadoA(nombre(limpieza.getAsignadoA()));
        dto.setFinalizadoPor(nombre(limpieza.getFinalizadoPor()));
        dto.setEstado(limpieza.getEstado());
        dto.setFechaInicio(limpieza.getFechaInicio());
        dto.setFechaFin(limpieza.getFechaFin());
        return dto;
    }

}
