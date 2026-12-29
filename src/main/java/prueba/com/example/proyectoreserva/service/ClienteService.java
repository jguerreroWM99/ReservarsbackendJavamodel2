package prueba.com.example.proyectoreserva.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import prueba.com.example.proyectoreserva.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.request.ClienteRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.ClienteResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.ClienteModel;
import prueba.com.example.proyectoreserva.repository.ClienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import prueba.com.example.proyectoreserva.dto.response.PageResponseDTO;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<ClienteResponseDTO> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public ClienteResponseDTO buscarPorDocumento(String numeroDocumento) {
        ClienteModel cliente = clienteRepository.findByNumeroDocumento(numeroDocumento)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con documento: " + numeroDocumento));
        return convertirADTO(cliente);
    }

    @Transactional
    public ClienteModel obtenerORegistrar(ClienteRequestDTO request) {
        return clienteRepository.findByNumeroDocumento(request.getNumeroDocumento())
                .map(existente -> {
                    existente.setNombres(request.getNombres());
                    existente.setApellidos(request.getApellidos());
                    if (request.getTelefono() != null) {
                        existente.setTelefono(request.getTelefono());
                    }
                    if (request.getEmail() != null && !request.getEmail().isBlank()) {
                        existente.setEmail(request.getEmail());
                    }
                    return clienteRepository.save(existente);
                })
                .orElseGet(() -> {
                    ClienteModel nuevo = new ClienteModel();
                    nuevo.setTipoDocumento(request.getTipoDocumento() != null ? request.getTipoDocumento() : "DNI");
                    nuevo.setNumeroDocumento(request.getNumeroDocumento());
                    nuevo.setNombres(request.getNombres());
                    nuevo.setApellidos(request.getApellidos());
                    nuevo.setTelefono(request.getTelefono());
                    nuevo.setEmail(request.getEmail());
                    return clienteRepository.save(nuevo);
                });
    }

    public ClienteResponseDTO convertirADTO(ClienteModel model) {
        if (model == null) return null;
        ClienteResponseDTO dto = new ClienteResponseDTO();
        dto.setId(model.getId());
        dto.setTipoDocumento(model.getTipoDocumento());
        dto.setNumeroDocumento(model.getNumeroDocumento());
        dto.setNombres(model.getNombres());
        dto.setApellidos(model.getApellidos());
        dto.setTelefono(model.getTelefono());
        dto.setEmail(model.getEmail());
        return dto;
    }
    public PageResponseDTO<ClienteResponseDTO> listarPaginado(int page, int size, String buscar) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        String buscarFiltro = (buscar != null && !buscar.isBlank()) ? buscar.trim() : null;

        Page<ClienteModel> resultado = clienteRepository.buscarPaginado(buscarFiltro, pageable);
        return PageResponseDTO.from(resultado.map(this::convertirADTO));
    }
}