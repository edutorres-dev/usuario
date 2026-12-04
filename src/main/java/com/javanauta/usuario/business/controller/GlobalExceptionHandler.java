
package com.javanauta.usuario.business.controller;

import com.javanauta.usuario.infrastructure.exception.ConflictException;
import com.javanauta.usuario.infrastructure.exception.ResourceNotFoundException;
import com.javanauta.usuario.infrastructure.exception.UnauthorizedException;
import com.javanauta.usuario.infrastructure.exception.dto.ErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;

// Aplica o tratamento de exceções de forma global às Controllers.
@ControllerAdvice
public class GlobalExceptionHandler {

    // Trata exceções quando um recurso não é encontrado.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFoundException(
            ResourceNotFoundException ex, HttpServletRequest request) {

        // Retorna HTTP 404 com os detalhes do erro.
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                buildError(
                        HttpStatus.NOT_FOUND.value(),
                        ex.getMessage(),
                        request.getRequestURI(),
                        "Recurso não encontrado"
                )
        );
    }

    // Trata exceções quando ocorre conflito de dados.
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponseDTO> handleConflictException(
            ConflictException ex, HttpServletRequest request) {

        // Retorna HTTP 409 com os detalhes do erro.
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                buildError(
                        HttpStatus.CONFLICT.value(),
                        ex.getMessage(),
                        request.getRequestURI(),
                        "Conflito de dados"
                )
        );
    }

    // Trata exceções quando o usuário não possui autorização.
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnauthorizedException(
            UnauthorizedException ex, HttpServletRequest request) {

        // Retorna HTTP 401 com os detalhes do erro.
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                buildError(
                        HttpStatus.UNAUTHORIZED.value(),
                        ex.getMessage(),
                        request.getRequestURI(),
                        "Não autorizado"
                )
        );
    }

    // Trata exceções quando os argumentos informados são inválidos.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handlerIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        // Retorna HTTP 400 com os detalhes do erro.
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                buildError(
                        HttpStatus.BAD_REQUEST.value(),
                        ex.getMessage(),
                        request.getRequestURI(),
                        "Argumento inválido"
                )
        );
    }

    // Monta o objeto com os detalhes da exceção.
    private ErrorResponseDTO buildError(
            int status, String mensagem, String path, String error) {

        return ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .message(mensagem)
                .error(error)
                .status(status)
                .path(path)
                .build();
    }
}
