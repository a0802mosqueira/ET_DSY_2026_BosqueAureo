package cl.duoc.bosque_aureo.dao;

import cl.duoc.bosque_aureo.dao.ArriendoDAO;
import cl.duoc.bosque_aureo.dao.PersistenciaException;
import cl.duoc.bosque_aureo.model.Arriendo;
import java.util.ArrayList;

public class ArriendoRepository {
    private final ArriendoDAO arriendoDAO;

    public ArriendoRepository(ArriendoDAO arriendoDAO) {
        this.arriendoDAO = arriendoDAO;
    }

    public void registrar(Arriendo arriendo) throws PersistenciaException {
        if (arriendoDAO.buscarPorCodigo(arriendo.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un arriendo con el código " + arriendo.getCodigo());
        }
        arriendoDAO.insertar(arriendo);
    }

    public void actualizar(Arriendo arriendo) throws PersistenciaException {
        arriendoDAO.actualizar(arriendo);
    }

    public void eliminarPorCodigo(String codigo) throws PersistenciaException {
        arriendoDAO.eliminarPorCodigo(codigo);
    }

    public Arriendo buscarPorCodigo(String codigo) throws PersistenciaException {
        return arriendoDAO.buscarPorCodigo(codigo);
    }

    public ArrayList<Arriendo> listarTodos() throws PersistenciaException {
        return arriendoDAO.listarTodos();
    }
}