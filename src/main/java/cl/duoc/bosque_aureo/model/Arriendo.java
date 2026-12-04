package cl.duoc.bosque_aureo.model;

public abstract class Arriendo {

    protected String cod_sala;
    protected int horas_uso;
    protected String nombreProfesor;
    protected boolean horario_esp;
    protected double precio_arriendo;
    protected int id;

    // constructor con parametros
    public Arriendo(String cod_sala, int horas_uso, String nombreProfesor, boolean horario_esp, double precio_arriendo) {
        this.cod_sala = cod_sala;
        this.horas_uso = horas_uso;
        this.nombreProfesor = nombreProfesor;
        this.horario_esp = horario_esp;
        this.precio_arriendo = precio_arriendo;
    }
    //constructor sin parametros
    public Arriendo() {
    }

    //getters and setters

    public String getCod_sala() {
        return cod_sala;
    }

    public void setCod_sala(String cod_sala) {
        this.cod_sala = cod_sala;
    }

    public int getHoras_uso() {
        return horas_uso;
    }

    public void setHoras_uso(int horas_uso) {
        this.horas_uso = horas_uso;
    }

    public String getNombreProfesor() {
        return nombreProfesor;
    }

    public void setNombreProfesor(String nombreProfesor) {
        this.nombreProfesor = nombreProfesor;
    }

    public boolean isHorario_esp() {
        return horario_esp;
    }

    public void setHorario_esp(boolean horario_esp) {
        this.horario_esp = horario_esp;
    }

    public double getPrecio_arriendo() {
        return precio_arriendo;
    }

    public void setPrecio_arriendo(double precio_arriendo) {
        this.precio_arriendo = precio_arriendo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0 ) {
            throw new IllegalArgumentException("El identificador no puede ser negativo");
        }
        this.id = id;
    }

    //
    public abstract double calcularCosto();

    @Override
    public String toString() {
        return "Arriendo{" +
                "cod_sala='" + cod_sala + '\'' +
                ", horas_uso=" + horas_uso +
                ", nombreProfesor='" + nombreProfesor + '\'' +
                ", horario_esp=" + horario_esp +
                ", precio_arriendo=" + precio_arriendo +
                ", id=" + id +
                '}';
    }
}
