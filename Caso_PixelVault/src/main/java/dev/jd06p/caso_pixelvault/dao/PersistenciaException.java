package dev.jd06p.caso_pixelvault.dao;

public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String message, Throwable cause){
        super(message,cause);
    }
}
