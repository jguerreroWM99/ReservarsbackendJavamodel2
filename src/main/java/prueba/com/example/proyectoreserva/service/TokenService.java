package prueba.com.example.proyectoreserva.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import prueba.com.example.proyectoreserva.model.UsuarioModel;
import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final long horas;

    public TokenService(JwtEncoder jwtEncoder, @Value("${app.jwt.horas}") long horas) {
        this.jwtEncoder = jwtEncoder;
        this.horas = horas;
    }

    public String generar(UsuarioModel usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getUsername())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(Duration.ofHours(horas)))
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }
}
