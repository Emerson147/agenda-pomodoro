package com.emersondev.agendahunter.domain.exception;

public class DomainException extends RuntimeException {

    public enum Tipo {
        BAD_REQUEST,
        UNAUTHORIZED,
        FORBIDDEN,
        NOT_FOUND,
        CONFLICT
    }

    private final Tipo tipo;

    public DomainException(String message) {
        this(message, Tipo.BAD_REQUEST);
    }

    public DomainException(String message, Tipo tipo) {
        super(message);
        this.tipo = tipo != null ? tipo : Tipo.BAD_REQUEST;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public static DomainException unauthorized(String message) {
        return new DomainException(message, Tipo.UNAUTHORIZED);
    }

    public static DomainException forbidden(String message) {
        return new DomainException(message, Tipo.FORBIDDEN);
    }

    public static DomainException notFound(String message) {
        return new DomainException(message, Tipo.NOT_FOUND);
    }

    public static DomainException conflict(String message) {
        return new DomainException(message, Tipo.CONFLICT);
    }
}
