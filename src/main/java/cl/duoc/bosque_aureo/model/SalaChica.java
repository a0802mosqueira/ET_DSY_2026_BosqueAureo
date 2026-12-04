package cl.duoc.bosque_aureo.model;

public class SalaChica extends Arriendo{
    @Override
    public double calcularCosto() {
        return horas_uso * 7500;
    }

    //atributos
    private int cantidadPersonas;
    private boolean equipamiento;

    //construct

    public SalaChica(String cod_sala, int horas_uso, String profesor, boolean horario_esp, double precio_arriendo, int cantidadPersonas, boolean equipamiento) {
        super(cod_sala, horas_uso, profesor, horario_esp, precio_arriendo);
        this.cantidadPersonas = cantidadPersonas;
        this.equipamiento = equipamiento;
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        this.cantidadPersonas = cantidadPersonas;
    }

    public boolean isEquipamiento() {
        return equipamiento;
    }

    public void setEquipamiento(boolean equipamiento) {
        this.equipamiento = equipamiento;
    }

    @Override
    public String toString() {
        return "SalaChica{" +
                "cantidadPersonas=" + cantidadPersonas +
                ", equipamiento=" + equipamiento +
                '}';
    }
}
