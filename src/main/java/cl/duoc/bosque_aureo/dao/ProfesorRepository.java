package cl.duoc.bosque_aureo.dao;

import cl.duoc.bosque_aureo.model.Profesor;

import java.util.UUID;

public class ProfesorRepository {

    private static final String TELEFONO_POR_DEFECTO = "90000000";
    private static final String MODALIDAD_POR_DEFECTO = "porcentaje";

    private final ProfesorDAO profesorDAO;

    public ProfesorRepository(ProfesorDAO profesorDAO) {
        if (profesorDAO == null) {
            throw new IllegalArgumentException("El DAO de profesor no puede ser nulo.");
        }
        this.profesorDAO = profesorDAO;
    }

    public Profesor obtenerOCrearPorTexto(String textoIngresado) throws PersistenciaException {
        if (textoIngresado == null || textoIngresado.isBlank()) {
            return null;
        }

        String limpio = textoIngresado.trim();

        Profesor existentePorRut = profesorDAO.buscarPorRut(limpio);
        if (existentePorRut != null) {
            return existentePorRut;
        }

        Profesor existentePorNombre = profesorDAO.buscarPorNombre(limpio);
        if (existentePorNombre != null) {
            return existentePorNombre;
        }

        String rutGenerado = "S-RUT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Profesor nuevo = new Profesor(rutGenerado, limpio, TELEFONO_POR_DEFECTO, MODALIDAD_POR_DEFECTO);
        profesorDAO.insertar(nuevo);
        return nuevo;
    }
}