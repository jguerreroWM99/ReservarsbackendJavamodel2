package prueba.com.example.proyectoreserva.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import prueba.com.example.proyectoreserva.model.UsuarioModel;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {

    Optional<UsuarioModel> findByUsernameAndActivoTrue(String username);

    Optional<UsuarioModel> findByTipoDocumentoAndNumeroDocumentoAndFechaNacimientoAndEmail(
            String tipoDocumento,
            String numeroDocumento,
            LocalDate fechaNacimiento,
            String email
    );

    boolean existsByUsername(String username);

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByEmail(String email);
}