package com.javanauta.usuario.infrastructure.exception;

// Exceção para representar recursos não encontrados na aplicação.
public class ResourceNotFoundException extends RuntimeException {

    // Recebe a mensagem do erro.
    public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }

    // Recebe a mensagem e a causa original do erro.
    public ResourceNotFoundException(String mensagem, Throwable throwable) {
        super(mensagem, throwable);
    }
}