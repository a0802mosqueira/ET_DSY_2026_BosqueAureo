package cl.duoc.bosque_aureo.model;

public class SalaGrande extends Arriendo implements VerificarCapacidad{

    public static final String TIPO = "Sala Grande";
    private static final double TARIFA_HORA_OCASIONAL = 22000.0;
    private static final double PROMO_5_HORAS = 90000.0;
    private static final double PROMO_10_HORAS = 135000.0;
    private static final double PLAN_1_TOTAL = 198000.0;
    private static final double PLAN_2_TOTAL = 343200.0;
    private static final double PLAN_3_TOTAL = 475200.0;
    private static final double PLAN_4_TOTAL = 580800.0;

    private String tipoActividad;
    private int cantidadPersonas;
    private String modalidad;
    private int numeroPlanMensual;

    public SalaGrande(String codigo, String estado, int horaInicio, int cantidadHoras,
                      String tipoActividad, int cantidadPersonas, String modalidad, int numeroPlanMensual) {
        super(codigo, estado, horaInicio, cantidadHoras);
        setTipoActividad(tipoActividad);
        setCantidadPersonas(cantidadPersonas);
        setModalidad(modalidad);
        setNumeroPlanMensual(numeroPlanMensual);
    }

    public String getTipoActividad() {
        return tipoActividad;
    }

    public void setTipoActividad(String tipoActividad) {
        if (tipoActividad == null || tipoActividad.isBlank()) {
            throw new IllegalArgumentException("El tipo de actividad no puede estar vacío.");
        }
        String limpia = tipoActividad.trim();
        if (!limpia.equalsIgnoreCase("yoga")
                && !limpia.equalsIgnoreCase("sonoterapia")
                && !limpia.equalsIgnoreCase("mesas y sillas")) {
            throw new IllegalArgumentException("Actividad inválida. Use: yoga, sonoterapia o mesas y sillas.");
        }
        this.tipoActividad = limpia;
        if (this.cantidadPersonas > 0 && this.cantidadPersonas > obtenerCapacidadMaxima()) {
            throw new IllegalArgumentException("La cantidad de personas supera la capacidad máxima para " + this.tipoActividad + ".");
        }
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        if (cantidadPersonas <= 0) {
            throw new IllegalArgumentException("La cantidad de personas debe ser mayor que cero.");
        }
        int maxima = obtenerCapacidadMaxima();
        if (maxima > 0 && cantidadPersonas > maxima) {
            throw new IllegalArgumentException("La cantidad de personas no puede superar " + maxima + " para la actividad seleccionada.");
        }
        this.cantidadPersonas = cantidadPersonas;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (modalidad == null || modalidad.isBlank()) {
            throw new IllegalArgumentException("La modalidad no puede estar vacía.");
        }
        String limpia = modalidad.trim();
        if (!limpia.equalsIgnoreCase("ocasional") && !limpia.equalsIgnoreCase("mensual")) {
            throw new IllegalArgumentException("Modalidad inválida. Use: ocasional o mensual.");
        }
        this.modalidad = limpia;
        if (this.modalidad.equalsIgnoreCase("ocasional") && getCantidadHoras() < 2) {
            throw new IllegalArgumentException("En Sala Grande ocasional el arriendo mínimo es de 2 horas.");
        }
    }

    public int getNumeroPlanMensual() {
        return numeroPlanMensual;
    }

    public void setNumeroPlanMensual(int numeroPlanMensual) {
        if (this.modalidad != null && this.modalidad.equalsIgnoreCase("mensual")) {
            if (numeroPlanMensual < 1 || numeroPlanMensual > 4) {
                throw new IllegalArgumentException("El número de plan mensual debe estar entre 1 y 4.");
            }
        } else {
            if (numeroPlanMensual < 0 || numeroPlanMensual > 4) {
                throw new IllegalArgumentException("El número de plan mensual debe estar entre 0 y 4.");
            }
        }
        this.numeroPlanMensual = numeroPlanMensual;
    }

    public int obtenerCapacidadMaxima() {
        if (tipoActividad != null && tipoActividad.equalsIgnoreCase("yoga")) {
            return 20;
        }
        if (tipoActividad != null && tipoActividad.equalsIgnoreCase("sonoterapia")) {
            return 25;
        }
        if (tipoActividad != null && tipoActividad.equalsIgnoreCase("mesas y sillas")) {
            return 30;
        }
        return 0;
    }

    @Override
    public boolean dentroDeCapacidad() {
        int maxima = obtenerCapacidadMaxima();
        if (maxima > 0 && cantidadPersonas > 0 && cantidadPersonas <= maxima) {
            return true;
        }
        return false;

    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValorArriendo() {
        if (modalidad != null && modalidad.equalsIgnoreCase("mensual")) {
            if (numeroPlanMensual == 1) {
                return PLAN_1_TOTAL;
            }
            if (numeroPlanMensual == 2) {
                return PLAN_2_TOTAL;
            }
            if (numeroPlanMensual == 3) {
                return PLAN_3_TOTAL;
            }
            if (numeroPlanMensual == 4) {
                return PLAN_4_TOTAL;
            }
        }

        int horas = getCantidadHoras();
        double monto;
        if (horas == 10) {
            monto = PROMO_10_HORAS;
        } else if (horas == 5) {
            monto = PROMO_5_HORAS;
        } else {
            monto = horas * TARIFA_HORA_OCASIONAL;
        }

        return aplicarHorarioEspecial(monto);
    }
}