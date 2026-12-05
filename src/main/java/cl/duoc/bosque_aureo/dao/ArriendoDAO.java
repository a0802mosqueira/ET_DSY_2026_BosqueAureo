package cl.duoc.bosque_aureo.dao;

import java.util.ArrayList;
import cl.duoc.bosque_aureo.model.Arriendo;

public interface ArriendoDAO {

    void insertar(Arriendo arriendo) throws PersistenciaException;

    Arriendo buscarPorCodigo(String codigo) throws PersistenciaException;

    ArrayList<Arriendo> listarTodos() throws PersistenciaException;

    void actualizar(Arriendo arriendo) throws PersistenciaException;

    void eliminarPorCodigo(String codigo) throws PersistenciaException;
}