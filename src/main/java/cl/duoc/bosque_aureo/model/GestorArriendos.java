package cl.duoc.bosque_aureo.model;

import java.util.ArrayList;

public class GestorArriendos {

    private ArrayList<Arriendo> listaArriendos;

    public GestorArriendos() {
        this.listaArriendos = new ArrayList<Arriendo>();
    }

    public boolean agregarArriendo(Arriendo arriendo) {
        if (arriendo == null || arriendo.getCodigo() == null) {
            return false;
        }
        if (buscarPorCodigo(arriendo.getCodigo()) != null) {
            return false;
        }
        listaArriendos.add(arriendo);
        return true;
    }

    public Arriendo buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (int i = 0; i < listaArriendos.size(); i++) {
            Arriendo actual = listaArriendos.get(i);
            if (actual.getCodigo() != null && actual.getCodigo().equalsIgnoreCase(codigo)) {
                return actual;
            }
        }
        return null;
    }

    public boolean eliminarPorCodigo(String codigo) {
        Arriendo encontrado = buscarPorCodigo(codigo);
        if (encontrado != null) {
            listaArriendos.remove(encontrado);
            return true;
        }
        return false;
    }

    public double calcularTotalArriendos() {
        double total = 0.0;
        for (int i = 0; i < listaArriendos.size(); i++) {
            Arriendo actual = listaArriendos.get(i);
            total = total + actual.calcularValorArriendo();
        }
        return total;
    }

    public ArrayList<Arriendo> getListaArriendos() {
        return listaArriendos;
    }
}