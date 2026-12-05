package cl.duoc.bosque_aureo.dao;

import java.sql.SQLException;

public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String message, SQLException e) {
        super(message, e);
    }
}