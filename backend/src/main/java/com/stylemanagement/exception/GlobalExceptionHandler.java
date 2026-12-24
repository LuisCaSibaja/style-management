package com.stylemanagement.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

//La etiqueta se usa para marcar una clase como un manejador de excepciones. 
//la clase intercepta y transforme excepciones en respuestas HTTP, 
//facilitando la gestión de errores API REST
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    // HTTP 400 errores de validación campo por campo (Requisito #4)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> manejarValidaciones(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Error de validación");
        body.put("campos", errores);
        return ResponseEntity.badRequest().body(body);
    }

    // HTTP 404 recurso no encontrado
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<?> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return construirRespuesta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // HTTP 409 concurrencia optimista o cédula duplicada (Requisito #2)
    @ExceptionHandler({ConflictoException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<?> manejarConflicto(Exception ex) {
        return construirRespuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    private ResponseEntity<?> construirRespuesta(HttpStatus status, String mensaje) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("mensaje", mensaje);
        return ResponseEntity.status(status).body(body);
    }

    // HTTP 403 Sin permisos (ej. EMPLEADO intentando eliminar un producto)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> manejarAccesoDenegado(AccessDeniedException ex) {
        return construirRespuesta(HttpStatus.FORBIDDEN, "No tiene permisos para realizar esta acción.");
    }

    // HTTP 401 credenciales incorrectas
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<?> manejarNoAutenticado(AuthenticationException ex) {
        return construirRespuesta(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos.");
    }

    // HTTP 409 para violaciones de integridad de datos (por ejemplo, eliminar un cliente que tiene pedidos) o eliminar un producto ya usado en un pedido
    //Si no se usa esto debe salir error de servidor HTTP 500, pero con esto se puede manejar y dar un mensaje más entendible al usuario
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> manejarIntegridadDatos(DataIntegrityViolationException ex) {
        return construirRespuesta(
                HttpStatus.CONFLICT,
                "No se puede eliminar o modificar el registro porque está siendo utilizado por otro dato (por ejemplo, un pedido existente)."
        );
    }
}
