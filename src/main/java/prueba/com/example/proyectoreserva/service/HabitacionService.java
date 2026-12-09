package prueba.com.example.proyectoreserva.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.request.HabitacionRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.HabitacionResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.HabitacionModel;
import prueba.com.example.proyectoreserva.repository.HabitacionRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitacionService {

    private final HabitacionRepository habitacionRepository;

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
        HabitacionModel habitacion = habitacionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Habitación no encontrada con ID: " + id));

        habitacion.setNumero(request.getNumero());
        habitacion.setTipo(request.getTipo());
        habitacion.setPrecioBloqueHoras(request.getPrecioBloqueHoras());
        habitacion.setHorasBase(request.getHorasBase());
        habitacion.setPrecioHoraAdicional(request.getPrecioHoraAdicional());
        habitacion.setPrecioNoche(request.getPrecioNoche());

        if (request.getEstado() != null) {
            habitacion.setEstado(request.getEstado().toUpperCase());
        }

        return convertirADTO(habitacionRepository.save(habitacion));
    }

    @Transactional
    public HabitacionResponseDTO cambiarEstado(Long id, String nuevoEstado) {
        HabitacionModel habitacion = habitacionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Habitación no encontrada con ID: " + id));

        habitacion.setEstado(nuevoEstado.toUpperCase());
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
}