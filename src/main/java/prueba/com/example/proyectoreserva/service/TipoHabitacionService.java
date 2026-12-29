package prueba.com.example.proyectoreserva.service;
import prueba.com.example.proyectoreserva.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import prueba.com.example.proyectoreserva.exception.BusinessException;
import prueba.com.example.proyectoreserva.model.TipoHabitacionModel;
import prueba.com.example.proyectoreserva.repository.TipoHabitacionRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TipoHabitacionService {

    private final TipoHabitacionRepository repository;

    public List<TipoHabitacionModel> listarActivos() {
        return repository.findByActivoTrue();
    }

    public List<TipoHabitacionModel> listarTodos() {
        return repository.findAll();
    }
    public void eliminar(Long id) {
        TipoHabitacionModel existente = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de habitación no encontrado"));
        repository.delete(existente);
    }

    public TipoHabitacionModel crear(String nombre) {
        String nombreLimpio = nombre.trim().toUpperCase();
        if (repository.findByNombreIgnoreCase(nombreLimpio).isPresent()) {
            throw new BusinessException("El tipo de habitación '" + nombreLimpio + "' ya existe");
        }
        TipoHabitacionModel nuevo = new TipoHabitacionModel();
        nuevo.setNombre(nombreLimpio);
        nuevo.setActivo(true);
        return repository.save(nuevo);
    }

    public TipoHabitacionModel actualizar(Long id, String nuevoNombre, boolean activo) {
        TipoHabitacionModel existente = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de habitación no encontrado"));
        String nombreLimpio = nuevoNombre.trim().toUpperCase();
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombreLimpio, id)) {
            throw new BusinessException("El tipo de habitación '" + nombreLimpio + "' ya existe");
        }
        existente.setNombre(nombreLimpio);

        existente.setActivo(activo);
        return repository.save(existente);
    }
}