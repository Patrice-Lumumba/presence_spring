package be.centrelinguistique.qr.exception;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(QrException.class)
    public ResponseEntity<Map<String,String>> handle(QrException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,String>> handleGeneric(Exception e) {
        return ResponseEntity.internalServerError().body(Map.of("error","Erreur interne."));
    }
}
