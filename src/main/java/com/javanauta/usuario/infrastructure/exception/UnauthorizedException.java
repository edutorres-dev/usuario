package com.javanauta.usuario.infrastructure.exception;

import org.springframework.security.core.AuthenticationException;

// Exceção para representar falhas de autenticação do usuário.
public class UnauthorizedException extends AuthenticationException {

    // Recebe a mensagem do erro.
    public UnauthorizedException(String mensagem) {
        super(mensagem);
    }

    // Recebe a mensagem e a causa original do erro.
    public UnauthorizedException(String mensagem, Throwable throwable) {
        super(mensagem, throwable);
    }
}