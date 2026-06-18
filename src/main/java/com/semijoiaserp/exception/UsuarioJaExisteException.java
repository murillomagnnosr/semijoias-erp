package com.semijoiaserp.exception;

public class UsuarioJaExisteException extends RuntimeException {

    public UsuarioJaExisteException(String mensagem) {
        super(mensagem);
    }

    public UsuarioJaExisteException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
