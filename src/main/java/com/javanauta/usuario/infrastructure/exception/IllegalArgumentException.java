
package com.javanauta.usuario.infrastructure.exception;

// Exceção para representar argumentos inválidos na aplicação.
public class IllegalArgumentException extends RuntimeException {

  // Recebe a mensagem do erro.
  public IllegalArgumentException(String mensagem) {
    super(mensagem);
  }

  // Recebe a mensagem e a causa original do erro.
  public IllegalArgumentException(String mensagem, Throwable throwable) {
    super(mensagem, throwable);
  }
}
