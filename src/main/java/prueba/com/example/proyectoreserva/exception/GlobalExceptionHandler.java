package prueba.com.example.proyectoreserva.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException ex) {
        return construir(HttpStatus.BAD_REQUEST, "Error de validación", ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return construir(HttpStatus.NOT_FOUND, "No encontrado", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>>
    handleValidationErrors(MethodArgumentNotValidException ex) {
        String primerError = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Datos de entrada inválidos");
        return construir(HttpStatus.BAD_REQUEST, "Error de validación", primerError);
    }


    @ExceptionHandler({HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, Object>> handleFormatoInvalido(Exception ex) {
    return construir(HttpStatus.BAD_REQUEST, "Solicitud inválida", "Los datos enviados tienen un formato incorrecto");
}

@ExceptionHandler(DataIntegrityViolationException.class)
public ResponseEntity<Map<String, Object>> handleIntegridad(DataIntegrityViolationException ex)
{
    log.warn("Violación de integridad de datos", ex);
    return construir(HttpStatus.CONFLICT, "Conflicto de datos", "Los datos están duplicados o en uso");
}

@ExceptionHandler(Exception.class)
public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
    // Errores propios de Spring: ruta inexistente (404), método no permitido (405), etc.
    if (ex instanceof ErrorResponse errorResponse) {
        return construir(errorResponse.getStatusCode(), "Solicitud inválida", "No se pudo procesar la solicitud");
    }
    log.error("Error no controlado", ex);
    return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", "Ocurrió un error inesperado");
}


private ResponseEntity<Map<String, Object>> construir(HttpStatusCode status, String error,
                                                      String mensaje) {
    Map<String, Object> response = new HashMap<>();
    response.put("timestamp", LocalDateTime.now());
    response.put("status", status.value());
    response.put("error", error);
    response.put("mensaje", mensaje);
    return ResponseEntity.status(status).body(response);
}

}