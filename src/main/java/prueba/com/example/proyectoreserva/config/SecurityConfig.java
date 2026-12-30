package prueba.com.example.proyectoreserva.config;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import prueba.com.example.proyectoreserva.model.UsuarioModel;
import prueba.com.example.proyectoreserva.repository.UsuarioRepository;
import java.io.IOException;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final UsuarioRepository usuarioRepository;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint sinSesion = (request, response, ex) ->
                responder(response, 401, "No autenticado", "Debe iniciar sesión");
        AccessDeniedHandler sinPermiso = (request, response, ex) ->
                responder(response, 403, "Acceso denegado", "No tiene permiso para realizar esta acción");

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/restablecer-password").permitAll()
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/tipos-habitacion").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers("/api/tipos-habitacion/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/habitaciones/**").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers(HttpMethod.PATCH, "/api/habitaciones/*/estado").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers("/api/habitaciones/**").hasRole("ADMIN")
                        .requestMatchers("/api/reservas/**", "/api/clientes/**").hasAnyRole("ADMIN", "RECEPCIONISTA")
                        .requestMatchers(HttpMethod.PATCH, "/api/limpiezas/habitaciones/*/tomar").hasRole("LIMPIEZA")
                        .requestMatchers(HttpMethod.PATCH, "/api/limpiezas/habitaciones/*/terminar").hasAnyRole("ADMIN", "RECEPCIONISTA", "LIMPIEZA")
                        .requestMatchers(HttpMethod.GET, "/api/limpiezas/pendientes").hasAnyRole("ADMIN", "RECEPCIONISTA", "LIMPIEZA")
                        .requestMatchers("/api/limpiezas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/notificaciones").hasAnyRole("ADMIN", "RECEPCIONISTA", "LIMPIEZA")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(this::autenticar))
                        .authenticationEntryPoint(sinSesion)
                        .accessDeniedHandler(sinPermiso))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(sinSesion)
                        .accessDeniedHandler(sinPermiso));
        return http.build();
    }

    private AbstractAuthenticationToken autenticar(Jwt jwt) {
        UsuarioModel usuario = usuarioRepository.findByUsernameAndActivoTrue(jwt.getSubject())
                .orElseThrow(() -> new InvalidBearerTokenException("Usuario inexistente o inactivo"));
        return new JwtAuthenticationToken(jwt,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name())));
    }

    private void responder(HttpServletResponse response, int status, String error, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"status\":" + status + ",\"error\":\"" + error + "\",\"mensaje\":\"" + mensaje + "\"}");
    }
}