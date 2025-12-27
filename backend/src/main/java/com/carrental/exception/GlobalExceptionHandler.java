package com.carrental.exception;

import com.carrental.dto.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {
        
        Map<String, String> details = new HashMap<>();
        details.put("timestamp", LocalDateTime.now().toString());
        details.put("path", request.getDescription(false).replace("uri=", ""));
        
        ApiResponse<Object> response = ApiResponse.error(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );
        response.setData(details);
        
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(
            BusinessException ex, WebRequest request) {
        
        Map<String, String> details = new HashMap<>();
        details.put("timestamp", LocalDateTime.now().toString());
        details.put("path", request.getDescription(false).replace("uri=", ""));
        
        ApiResponse<Object> response = ApiResponse.error(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );
        response.setData(details);
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        Map<String, String> details = new HashMap<>();
        details.put("timestamp", LocalDateTime.now().toString());
        details.put("path", request.getDescription(false).replace("uri=", ""));
        errors.put("details", details.toString());
        
        ApiResponse<Map<String, String>> response = ApiResponse.error(
                "Erreur de validation des données",
                HttpStatus.BAD_REQUEST.value()
        );
        response.setData(errors);
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentialsException(
            BadCredentialsException ex, WebRequest request) {
        
        Map<String, String> details = new HashMap<>();
        details.put("timestamp", LocalDateTime.now().toString());
        details.put("path", request.getDescription(false).replace("uri=", ""));
        
        ApiResponse<Object> response = ApiResponse.error(
                "Email ou mot de passe incorrect",
                HttpStatus.UNAUTHORIZED.value()
        );
        response.setData(details);
        
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        
        Map<String, String> details = new HashMap<>();
        details.put("timestamp", LocalDateTime.now().toString());
        details.put("path", request.getDescription(false).replace("uri=", ""));
        
        ApiResponse<Object> response = ApiResponse.error(
                "Accès non autorisé. Vous n'avez pas les permissions nécessaires.",
                HttpStatus.FORBIDDEN.value()
        );
        response.setData(details);
        
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        Map<String, String> details = new HashMap<>();
        details.put("timestamp", LocalDateTime.now().toString());
        details.put("path", request.getDescription(false).replace("uri=", ""));
        
        ApiResponse<Object> response = ApiResponse.error(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );
        response.setData(details);
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGlobalException(
            Exception ex, WebRequest request) {
        
        Map<String, String> details = new HashMap<>();
        details.put("timestamp", LocalDateTime.now().toString());
        details.put("path", request.getDescription(false).replace("uri=", ""));
        details.put("error", ex.getClass().getName());
        
        // Log the exception (in production, use a proper logger)
        System.err.println("Une erreur inattendue est survenue: " + ex.getMessage());
        ex.printStackTrace();
        
        ApiResponse<Object> response = ApiResponse.error(
                "Une erreur interne du serveur est survenue. Veuillez réessayer plus tard.",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        response.setData(details);
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}