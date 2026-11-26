package com.sant1sz.alertalote.exception;

/** Se lanza cuando la operación choca con datos existentes. Responde 409. */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) { super(mensaje); }
}
