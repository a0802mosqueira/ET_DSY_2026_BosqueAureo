package cl.duoc.bosque_aureo.dao;

import cl.duoc.bosque_aureo.model.Profesor;

public interface ProfesorDAO {

    Profesor buscarPorNombre(String nombreCompleto) throws PersistenciaException;

    Profesor buscarPorRut(String rut) throws PersistenciaException;

    int insertar(Profesor profesor) throws PersistenciaException;
}