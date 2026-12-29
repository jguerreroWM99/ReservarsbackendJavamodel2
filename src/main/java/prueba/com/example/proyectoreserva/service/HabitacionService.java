package prueba.com.example.proyectoreserva.service;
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
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitacionService {

    private final HabitacionRepository habitacionRepository;

    private static final Set<String> ESTADOS_VALIDOS =
            Set.of("DISPONIBLE", "OCUPADA", "LIMPIEZA", "MANTENIMIENTO");

    private final ReservaRepository reservaRepository;

    public List<HabitacionResponseDTO> listarTodas() {
        return habitacionRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<HabitacionResponseDTO> listarPorEstado(String estado) {
        return habitacionRepository.findByEstado(estado.toUpperCase())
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
        habitacion.setEstado("DISPONIBLE");

        return convertirADTO(habitacionRepository.save(habitacion));
    }

    @Transactional
    public HabitacionResponseDTO actualizar(Long id, HabitacionRequestDTO request) {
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
            aplicarCambioEstado(habitacion, request.getEstado());
        }

        return convertirADTO(habitacionRepository.save(habitacion));
    }

    @Transactional
    public HabitacionResponseDTO cambiarEstado(Long id, String nuevoEstado) {
        HabitacionModel habitacion = habitacionRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habitación no encontrada con ID: " + id));
        aplicarCambioEstado(habitacion, nuevoEstado);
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
            resultado = habitacionRepository.findByEstado(estado.toUpperCase(), pageable);
        } else {
            resultado = habitacionRepository.findAll(pageable);
        }

        return PageResponseDTO.from(resultado.map(this::convertirADTO));
    }
    public Map<String, Long> obtenerConteoEstados() {
        long disponibles = habitacionRepository.countByEstado("DISPONIBLE");
        long ocupadas = habitacionRepository.countByEstado("OCUPADA");
        long limpieza = habitacionRepository.countByEstado("LIMPIEZA");

        long todas = habitacionRepository.count();

        Map<String, Long> conteo = new HashMap<>();
        conteo.put("todas", todas);
        conteo.put("disponibles", disponibles);
        conteo.put("ocupadas", ocupadas);
        conteo.put("limpieza", limpieza);
        return conteo;
    }
    private void aplicarCambioEstado(HabitacionModel habitacion, String estadoSolicitado) {
        String nuevoEstado = estadoSolicitado.trim().toUpperCase();

        if (!ESTADOS_VALIDOS.contains(nuevoEstado)) {
            throw new BusinessException("Estado no válido: " + estadoSolicitado);
        }
        if (nuevoEstado.equals(habitacion.getEstado())) {
            return;
        }
        if ("OCUPADA".equals(nuevoEstado)) {
            throw new BusinessException("Una habitación solo pasa a OCUPADA al registrar un ingreso");
        }
        if (reservaRepository.existsByHabitacionIdAndEstado(habitacion.getId(), "EN_CURSO")) {
            throw new BusinessException("La habitación tiene una estadía en curso. Finalícela primero");
        }
        habitacion.setEstado(nuevoEstado);
    }
}