
package com.javanauta.usuario.infrastructure.exception;

// Exceção para representar conflitos na aplicação.
public class ConflictException extends RuntimeException {

    // Recebe a mensagem do conflito.
    public ConflictException(String mensagem) {
        super(mensagem);
    }

    // Recebe a mensagem e a causa original do erro.
    public ConflictException(String mensagem, Throwable throwable) {
        super(mensagem, throwable);
    }
}
