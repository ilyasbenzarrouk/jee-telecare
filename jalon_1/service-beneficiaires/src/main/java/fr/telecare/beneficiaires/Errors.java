package fr.telecare.beneficiaires;

import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
class Errors {
    static ResponseStatusException missing(String resource) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, resource + " introuvable");
    }
    static ResponseStatusException conflict(String detail) {
        return new ResponseStatusException(HttpStatus.CONFLICT, detail);
    }
    static ResponseStatusException invalid(String detail) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, detail);
    }
    static ResponseStatusException unavailable(String detail) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, detail);
    }
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> business(ResponseStatusException e) {
        return response(e.getStatusCode().value(), e.getReason());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> invalidBody(MethodArgumentNotValidException e) {
        var first = e.getBindingResult().getFieldErrors().get(0);
        return response(400, first.getField() + " : " + first.getDefaultMessage());
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
        org.springframework.web.bind.ServletRequestBindingException.class})
    ResponseEntity<?> malformed(Exception e) { return response(400, "Paramètre ou JSON invalide"); }
    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    ResponseEntity<?> duplicate(RuntimeException e) { return response(409, "Conflit avec une écriture existante"); }
    private ResponseEntity<?> response(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("status", status, "detail", message));
    }
}
