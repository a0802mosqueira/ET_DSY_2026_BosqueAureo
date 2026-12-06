package cl.duoc.bosque_aureo.model;

public abstract class Arriendo {

    public static final int HORA_INICIO_HORARIO_ESPECIAL = 19;
    public static final double VALOR_HORARIO_ESPECIAL = 16500.0;

    private Profesor profesor;
    private int id;
    private String codigo;
    private String estado;
    private int horaInicio;
    private int cantidadHoras;

    protected Arriendo(String codigo, String estado, int horaInicio, int cantidadHoras) {
        setCodigo(codigo);
        setEstado(estado);
        setHoraInicio(horaInicio);
        setCantidadHoras(cantidadHoras);
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public void setProfesor(Profesor profesor) {
        this.profesor = profesor;
    }

    public int getId() {
        return id;
    }



    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        String limpio = estado.trim();
        if (!limpio.equalsIgnoreCase("Disponible")
                && !limpio.equalsIgnoreCase("Arrendado")
                && !limpio.equalsIgnoreCase("Pendiente de pago")) {
            throw new IllegalArgumentException("Estado inválido. Use: Disponible, Arrendado o Pendiente de pago.");
        }
        this.estado = limpio;
    }

    public int getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(int horaInicio) {
        if (horaInicio < 0 || horaInicio > 23) {
            throw new IllegalArgumentException("La hora de inicio debe estar entre 0 y 23.");
        }
        this.horaInicio = horaInicio;
    }

    public int getCantidadHoras() {
        return cantidadHoras;
    }

    public void setCantidadHoras(int cantidadHoras) {
        if (cantidadHoras <= 0 || cantidadHoras > 24) {
            throw new IllegalArgumentException("La cantidad de horas debe estar entre 1 y 24.");
        }
        this.cantidadHoras = cantidadHoras;
    }

    public boolean aplicaHorarioEspecial() {
        int horaTermino = this.horaInicio + this.cantidadHoras;
        if (this.horaInicio >= HORA_INICIO_HORARIO_ESPECIAL || horaTermino > HORA_INICIO_HORARIO_ESPECIAL) {
            return true;
        }
        return false;
    }

    public double calcularMinimoHorarioEspecial() {
        if (aplicaHorarioEspecial()) {
            return this.cantidadHoras * VALOR_HORARIO_ESPECIAL;
        }
        return 0.0;
    }

    protected double aplicarHorarioEspecial(double montoCalculado) {
        double valorHoraEspecial = 16500.0;
        if (this.horaInicio == 19) {
            return this.cantidadHoras * valorHoraEspecial;
        }
        if (this.horaInicio > 19 || (this.horaInicio + this.cantidadHoras) > 19) {
            return Math.max(montoCalculado, this.cantidadHoras * valorHoraEspecial);
        }
        return montoCalculado;

    }

    public abstract String getTipo();

    public abstract double calcularValorArriendo();
}