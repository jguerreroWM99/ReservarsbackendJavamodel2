package prueba.com.example.proyectoreserva.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prueba.com.example.proyectoreserva.dto.request.ClienteRequestDTO;
import prueba.com.example.proyectoreserva.dto.response.ClienteResponseDTO;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.ClienteModel;
import prueba.com.example.proyectoreserva.repository.ClienteRepository;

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
                .orElseThrow(() -> new BusinessException("Cliente no encontrado con documento: " + numeroDocumento));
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
                    return clienteRepository.save(existente);
                })
                .orElseGet(() -> {
                    ClienteModel nuevo = new ClienteModel();
                    nuevo.setTipoDocumento(request.getTipoDocumento() != null ? request.getTipoDocumento() : "DNI");
                    nuevo.setNumeroDocumento(request.getNumeroDocumento());
                    nuevo.setNombres(request.getNombres());
                    nuevo.setApellidos(request.getApellidos());
                    nuevo.setNacionalidad(request.getNacionalidad() != null ? request.getNacionalidad() : "PERUANA");
                    nuevo.setTelefono(request.getTelefono());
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
        dto.setNacionalidad(model.getNacionalidad());
        dto.setTelefono(model.getTelefono());
        return dto;
    }
}