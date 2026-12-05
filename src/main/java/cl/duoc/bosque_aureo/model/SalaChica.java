package cl.duoc.bosque_aureo.model;

public class SalaChica extends Arriendo implements VerificarCapacidad{

    public static final String TIPO = "Sala Chica";
    private static final double TARIFA_HORA = 7500.0;
    private static final double TARIFA_5_HORAS = 27000.0;
    private static final double TARIFA_8_HORAS = 48000.0;
    private static final double PLAN_MENSUAL_TOTAL = 90000.0;

    private String tipoUso;
    private int cantidadPersonas;
    private boolean usaPlanMensual;

    public SalaChica(String codigo, String estado, int horaInicio, int cantidadHoras,
                     String tipoUso, int cantidadPersonas, boolean usaPlanMensual) {
        super(codigo, estado, horaInicio, cantidadHoras);
        setTipoUso(tipoUso);
        setCantidadPersonas(cantidadPersonas);
        setUsaPlanMensual(usaPlanMensual);
    }

    public String getTipoUso() {
        return tipoUso;
    }

    public void setTipoUso(String tipoUso) {
        if (tipoUso == null || tipoUso.isBlank()) {
            throw new IllegalArgumentException("El tipo de uso no puede estar vacio");
        }
        String limpia = tipoUso.trim();
        if (!limpia.equalsIgnoreCase("individual") && !limpia.equalsIgnoreCase("yoga")) {
            throw new IllegalArgumentException("Tipo de uso inválido en Sala Chica. Use: individual o yoga");
        }
        this.tipoUso = limpia;
        if (this.cantidadPersonas > 0 && this.cantidadPersonas > obtenerCapacidadMaxima()) {
            throw new IllegalArgumentException("La cantidad de personas supera la capacidad máxima para " + this.tipoUso);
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
            throw new IllegalArgumentException("La cantidad de personas no puede superar " + maxima + " para el uso seleccionado");
        }
        this.cantidadPersonas = cantidadPersonas;
    }

    public boolean isUsaPlanMensual() {
        return usaPlanMensual;
    }

    public void setUsaPlanMensual(boolean usaPlanMensual) {
        this.usaPlanMensual = usaPlanMensual;
    }

    public int obtenerCapacidadMaxima() {
        if (tipoUso != null && tipoUso.equalsIgnoreCase("individual")) {
            return 1;
        }
        if (tipoUso != null && tipoUso.equalsIgnoreCase("yoga")) {
            return 4;
        }
        return 0;
    }

    @Override
    public boolean dentroDeCapacidad() {
        int maxima = obtenerCapacidadMaxima();
        if (maxima > 0 && cantidadPersonas > 0 && cantidadPersonas <= maxima) {
            return true;
        }
        return false;}

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValorArriendo() {
        if (usaPlanMensual) {
            return PLAN_MENSUAL_TOTAL;
        }

        int horas = getCantidadHoras();
        double monto;
        if (horas == 8) {
            monto = TARIFA_8_HORAS;
        } else if (horas == 5) {
            monto = TARIFA_5_HORAS;
        } else {
            monto = horas * TARIFA_HORA;
        }

        return aplicarHorarioEspecial(monto);
    }
}