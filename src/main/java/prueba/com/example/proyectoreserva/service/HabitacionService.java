package prueba.com.example.proyectoreserva.service;
import prueba.com.example.proyectoreserva.enums.EstadoHabitacion;
import prueba.com.example.proyectoreserva.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.request.HabitacionRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.HabitacionResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.HabitacionModel;
import prueba.com.example.proyectoreserva.repository.HabitacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import prueba.com.example.proyectoreserva.repository.ReservaRepository;
import prueba.com.example.proyectoreserva.enums.EstadoReserva;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitacionService {

    private final HabitacionRepository habitacionRepository;
    private final NotificacionService notificacionService;
    private final ReservaRepository reservaRepository;
    private final LimpiezaService limpiezaService;

    public List<HabitacionResponseDTO> listarTodas() {
        return habitacionRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<HabitacionResponseDTO> listarPorEstado(String estado) {
        return habitacionRepository.findByEstado(convertirEstado(estado))
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public HabitacionResponseDTO crear(HabitacionRequestDTO request) {
        if (habitacionRepository.existsByNumero(request.getNumero())) {
            throw new BusinessException("Ya existe la habitación número " + request.getNumero());
        }
        HabitacionModel habitacion = new HabitacionModel();
        habitacion.setNumero(request.getNumero());
        habitacion.setTipo(request.getTipo());
        habitacion.setPrecioBloqueHoras(request.getPrecioBloqueHoras() != null ? request.getPrecioBloqueHoras() : new BigDecimal("30.00"));
        habitacion.setHorasBase(request.getHorasBase() != null ? request.getHorasBase() : 3);
        habitacion.setPrecioHoraAdicional(request.getPrecioHoraAdicional() != null ? request.getPrecioHoraAdicional() : new BigDecimal("10.00"));
        habitacion.setPrecioNoche(request.getPrecioNoche() != null ? request.getPrecioNoche() : new BigDecimal("100.00"));
        habitacion.setEstado(EstadoHabitacion.DISPONIBLE);

        return convertirADTO(habitacionRepository.save(habitacion));
    }

    @Transactional
    public HabitacionResponseDTO actualizar(Long id, HabitacionRequestDTO request, String username) {
        HabitacionModel habitacion = habitacionRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habitación no encontrada con ID: " + id));

        if (habitacionRepository.existsByNumeroAndIdNot(request.getNumero(), id)) {
            throw new BusinessException("Ya existe otra habitación con el número " +
                    request.getNumero());
        }

        habitacion.setNumero(request.getNumero());
        habitacion.setTipo(request.getTipo());
        habitacion.setPrecioBloqueHoras(request.getPrecioBloqueHoras());
        habitacion.setHorasBase(request.getHorasBase());
        habitacion.setPrecioHoraAdicional(request.getPrecioHoraAdicional());
        habitacion.setPrecioNoche(request.getPrecioNoche());

        if (request.getEstado() != null) {
            aplicarCambioEstado(habitacion, request.getEstado(), username);
        }

        return convertirADTO(habitacionRepository.save(habitacion));
    }

    @Transactional
    public HabitacionResponseDTO cambiarEstado(Long id, String nuevoEstado, String username) {
        HabitacionModel habitacion = habitacionRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habitación no encontrada con ID: " + id));
        aplicarCambioEstado(habitacion, convertirEstado(nuevoEstado), username);
        return convertirADTO(habitacionRepository.save(habitacion));
    }

    private HabitacionResponseDTO convertirADTO(HabitacionModel model) {
        HabitacionResponseDTO dto = new HabitacionResponseDTO();
        dto.setId(model.getId());
        dto.setNumero(model.getNumero());
        dto.setTipo(model.getTipo());
        dto.setPrecioBloqueHoras(model.getPrecioBloqueHoras());
        dto.setHorasBase(model.getHorasBase());
        dto.setPrecioHoraAdicional(model.getPrecioHoraAdicional());
        dto.setPrecioNoche(model.getPrecioNoche());
        dto.setEstado(model.getEstado());
        return dto;
    }
    public PageResponseDTO<HabitacionResponseDTO> listarPaginado(int page, int size, String estado) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("numero").ascending());
        Page<HabitacionModel> resultado;

        if (estado != null && !estado.isBlank() && !"TODAS".equalsIgnoreCase(estado)) {
            resultado = habitacionRepository.findByEstado(convertirEstado(estado), pageable);
        } else {
            resultado = habitacionRepository.findAll(pageable);
        }

        return PageResponseDTO.from(resultado.map(this::convertirADTO));
    }

    public Map<String, Long> obtenerConteoEstados() {
        long disponibles = habitacionRepository.countByEstado(EstadoHabitacion.DISPONIBLE);
        long ocupadas = habitacionRepository.countByEstado(EstadoHabitacion.OCUPADA);
        long limpieza = habitacionRepository.countByEstado(EstadoHabitacion.LIMPIEZA);
        long mantenimiento = habitacionRepository.countByEstado(EstadoHabitacion.MANTENIMIENTO);

        long todas = habitacionRepository.count();

        Map<String, Long> conteo = new HashMap<>();
        conteo.put("todas", todas);
        conteo.put("disponibles", disponibles);
        conteo.put("ocupadas", ocupadas);
        conteo.put("limpieza", limpieza);
        conteo.put("mantenimiento", mantenimiento);
        return conteo;
    }
    private EstadoHabitacion convertirEstado(String estado) {
        try {
            return EstadoHabitacion.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Estado no válido: " + estado);
        }
    }

    private void aplicarCambioEstado(HabitacionModel habitacion, EstadoHabitacion nuevoEstado, String username) {
        if (nuevoEstado == habitacion.getEstado()) {
            return;
        }
        if (nuevoEstado == EstadoHabitacion.OCUPADA) {
            throw new BusinessException("Una habitación solo pasa a OCUPADA al registrar un ingreso");
        }
        if (reservaRepository.existsByHabitacionIdAndEstado(habitacion.getId(), EstadoReserva.EN_CURSO)) {
            throw new BusinessException("La habitación tiene una estadía en curso. Finalícela primero");
        }
        if (habitacion.getEstado() == EstadoHabitacion.MANTENIMIENTO && nuevoEstado != EstadoHabitacion.LIMPIEZA) {
            throw new BusinessException("Después de mantenimiento la habitación debe pasar a LIMPIEZA");
        }
        if (habitacion.getEstado() == EstadoHabitacion.LIMPIEZA) {
            limpiezaService.registrarSalida(habitacion, nuevoEstado, username);
        }
        habitacion.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoHabitacion.LIMPIEZA) {
            notificacionService.avisarPorLimpiar(habitacion);
        }
    }
}