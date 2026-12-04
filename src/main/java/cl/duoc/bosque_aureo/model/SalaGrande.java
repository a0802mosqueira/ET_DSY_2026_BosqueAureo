package cl.duoc.bosque_aureo.model;

public class SalaGrande extends Arriendo{
    //metodo del padre
    @Override
    public double calcularCosto() {
        return horas_uso * 22000;
    }

    //atributos

    private int cantidadPersonas;
    private String nombreActividad;

    //construct

    public SalaGrande(String cod_sala, int horas_uso, String profesor, boolean horario_esp, double precio_arriendo, int cantidadPersonas, String nombreActividad) {
        super(cod_sala, horas_uso, profesor, horario_esp, precio_arriendo);
        this.cantidadPersonas = cantidadPersonas;
        this.nombreActividad = nombreActividad;
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        this.cantidadPersonas = cantidadPersonas;
    }

    public String getNombreActividad() {
        return nombreActividad;
    }

    public void setNombreActividad(String nombreActividad) {
        this.nombreActividad = nombreActividad;
    }

    @Override
    public String toString() {
        return "SalaGrande{" +
                "cantidadPersonas=" + cantidadPersonas +
                ", nombreActividad='" + nombreActividad + '\'' +
                '}';
    }
}
