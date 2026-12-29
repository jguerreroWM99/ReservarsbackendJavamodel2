package prueba.com.example.proyectoreserva.service;
import prueba.com.example.proyectoreserva.enums.EstadoHabitacion;
import prueba.com.example.proyectoreserva.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.request.ReservaRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.ReservaResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.ClienteModel;
import prueba.com.example.proyectoreserva.model.HabitacionModel;
import prueba.com.example.proyectoreserva.model.ReservaModel;
import prueba.com.example.proyectoreserva.model.UsuarioModel;
import prueba.com.example.proyectoreserva.repository.HabitacionRepository;
import prueba.com.example.proyectoreserva.repository.ReservaRepository;
import prueba.com.example.proyectoreserva.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import prueba.com.example.proyectoreserva.enums.EstadoReserva;
import prueba.com.example.proyectoreserva.enums.Modalidad;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final HabitacionRepository habitacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteService clienteService;

    public List<ReservaResponseDTO> listarTodas() {
        return reservaRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<ReservaResponseDTO> listarEnCurso() {
        return reservaRepository.findByEstado(EstadoReserva.EN_CURSO)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReservaResponseDTO registrarIngreso(ReservaRequestDTO request) {
        UsuarioModel recepcionista = usuarioRepository.findById(request.getUsuarioRegistroId())
                .orElseThrow(() -> new BusinessException("Usuario de recepción no válido"));

        HabitacionModel habitacion = habitacionRepository.buscarPorIdConBloqueo(request.getHabitacionId()).orElseThrow(() -> new ResourceNotFoundException("Habitación no encontrada"));
        if (habitacion.getEstado() != EstadoHabitacion.DISPONIBLE) {
            throw new BusinessException("La habitación " + habitacion.getNumero() + " no está disponible (Estado: " + habitacion.getEstado() + ")");
        }

        ClienteModel titular = clienteService.obtenerORegistrar(request.getClienteTitular());
        ClienteModel acompanante = null;
        if (request.getAcompanante() != null && request.getAcompanante().getNumeroDocumento() != null
                && !request.getAcompanante().getNumeroDocumento().isBlank()) {
            acompanante = clienteService.obtenerORegistrar(request.getAcompanante());
        }

        LocalDateTime entrada = LocalDateTime.now();
        LocalDateTime salidaProgramada;
        BigDecimal montoBase;
        Modalidad modalidad = request.getModalidad();
        int tiempo = (request.getCantidadTiempo() != null && request.getCantidadTiempo() > 0) ? request.getCantidadTiempo() : 1;

        if (modalidad == Modalidad.POR_HORAS) {
            int horasBase = habitacion.getHorasBase();
            int horasTotales = Math.max(tiempo, horasBase);
            salidaProgramada = entrada.plusHours(horasTotales);

            int horasExtraIniciales = Math.max(0, horasTotales - horasBase);
            BigDecimal costoExtra = habitacion.getPrecioHoraAdicional().multiply(BigDecimal.valueOf(horasExtraIniciales));
            montoBase = habitacion.getPrecioBloqueHoras().add(costoExtra);
        } else {
            salidaProgramada = entrada.plusDays(tiempo).withHour(12).withMinute(0).withSecond(0);
            montoBase = habitacion.getPrecioNoche().multiply(BigDecimal.valueOf(tiempo));
        }

        ReservaModel reserva = new ReservaModel();
        reserva.setUsuarioRegistro(recepcionista);
        reserva.setClienteTitular(titular);
        reserva.setAcompanante(acompanante);
        reserva.setHabitacion(habitacion);
        reserva.setModalidad(modalidad);
        reserva.setCantidadTiempo(tiempo);
        reserva.setFechaHoraEntrada(entrada);
        reserva.setFechaHoraSalidaProgramada(salidaProgramada);
        reserva.setMontoBase(montoBase);
        reserva.setMontoExtra(BigDecimal.ZERO);
        reserva.setTotalPagar(montoBase);
        reserva.setMetodoPago(request.getMetodoPago());
        reserva.setEstado(EstadoReserva.EN_CURSO);

        habitacion.setEstado(EstadoHabitacion.OCUPADA);
        habitacionRepository.save(habitacion);

        return convertirADTO(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaResponseDTO finalizarEstadia(Long reservaId, BigDecimal montoExtraManual) {
        ReservaModel reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada"));

        if (reserva.getEstado() != EstadoReserva.EN_CURSO) {
            throw new BusinessException("Solo se pueden finalizar reservas que estén EN_CURSO");
        }
        if (montoExtraManual != null && montoExtraManual.signum() < 0) {
            throw new BusinessException("El monto extra no puede ser negativo");
        }

        LocalDateTime salidaReal = LocalDateTime.now();
        reserva.setFechaHoraSalidaReal(salidaReal);

        BigDecimal recargoPorTiempo = BigDecimal.ZERO;
        // Tolerancia de 15 minutos antes de cobrar hora adicional en modalidad POR_HORAS
        if (reserva.getModalidad() == Modalidad.POR_HORAS && salidaReal.isAfter(reserva.getFechaHoraSalidaProgramada().plusMinutes(15))) {
            long minutosExcedidos = Duration.between(reserva.getFechaHoraSalidaProgramada(), salidaReal).toMinutes();
            long horasCobrables = (long) Math.ceil(minutosExcedidos / 60.0);
            recargoPorTiempo = reserva.getHabitacion().getPrecioHoraAdicional().multiply(BigDecimal.valueOf(horasCobrables));
        }

        BigDecimal extraAdicional = (montoExtraManual != null) ? montoExtraManual : BigDecimal.ZERO;
        BigDecimal montoExtraTotal = recargoPorTiempo.add(extraAdicional);

        reserva.setMontoExtra(montoExtraTotal);
        reserva.setTotalPagar(reserva.getMontoBase().add(montoExtraTotal));
        reserva.setEstado(EstadoReserva.FINALIZADA);

        HabitacionModel habitacion = reserva.getHabitacion();
        habitacion.setEstado(EstadoHabitacion.LIMPIEZA);
        habitacionRepository.save(habitacion);

        return convertirADTO(reservaRepository.save(reserva));
    }

    private ReservaResponseDTO convertirADTO(ReservaModel model) {
        ReservaResponseDTO dto = new ReservaResponseDTO();
        dto.setId(model.getId());
        dto.setNumeroHabitacion(model.getHabitacion().getNumero());
        dto.setTipoHabitacion(model.getHabitacion().getTipo());
        dto.setNombreRecepcionista(model.getUsuarioRegistro().getNombres() + " " + model.getUsuarioRegistro().getApellidos());
        dto.setClienteTitular(clienteService.convertirADTO(model.getClienteTitular()));
        dto.setAcompanante(clienteService.convertirADTO(model.getAcompanante()));
        dto.setModalidad(model.getModalidad());
        dto.setCantidadTiempo(model.getCantidadTiempo());
        dto.setFechaHoraEntrada(model.getFechaHoraEntrada());
        dto.setFechaHoraSalidaProgramada(model.getFechaHoraSalidaProgramada());
        dto.setFechaHoraSalidaReal(model.getFechaHoraSalidaReal());
        dto.setMontoBase(model.getMontoBase());
        dto.setMontoExtra(model.getMontoExtra());
        dto.setTotalPagar(model.getTotalPagar());
        dto.setMetodoPago(model.getMetodoPago());
        dto.setEstado(model.getEstado());
        return dto;
    }

    public PageResponseDTO<ReservaResponseDTO> listarPaginado(int page, int size, String estado, String buscar) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaHoraEntrada").descending());

        EstadoReserva estadoFiltro = (estado != null && !estado.isBlank() && !"TODAS".equalsIgnoreCase(estado))
                ? convertirEstado(estado)
                : null;
        String buscarFiltro = (buscar != null && !buscar.isBlank()) ? buscar.trim() : null;

        Page<ReservaModel> resultado = reservaRepository.buscarPaginado(estadoFiltro, buscarFiltro, pageable);
        return PageResponseDTO.from(resultado.map(this::convertirADTO));
    }

    private EstadoReserva convertirEstado(String estado) {
        try {
            return EstadoReserva.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Estado no válido: " + estado);
        }
    }
}