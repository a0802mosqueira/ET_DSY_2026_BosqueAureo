package cl.duoc.bosque_aureo.model;

public class Profesor {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String modalidadPago;

    public Profesor(String rut, String nombreCompleto, String telefono, String modalidadPago) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setModalidadPago(modalidadPago);
    }


    public Profesor(int id, String rut, String nombreCompleto, String telefono, String modalidadPago) {
        setId(id);
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setModalidadPago(modalidadPago);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del profesor no puede ser negativo");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío");
        }
        String limpio = telefono.trim();
        if (limpio.length() < 8) {
            throw new IllegalArgumentException("El teléfono debe tener al menos 8 caracteres.");
        }
        this.telefono = limpio;
    }

    public String getModalidadPago() {
        return modalidadPago;
    }

    public void setModalidadPago(String modalidadPago) {
        if (modalidadPago == null || modalidadPago.isBlank()) {
            throw new IllegalArgumentException("La modalidad de pago no puede estar vacía");
        }
        String limpia = modalidadPago.trim();
        if (!limpia.equalsIgnoreCase("fijo mensual") && !limpia.equalsIgnoreCase("porcentaje")) {
            throw new IllegalArgumentException("Modalidad de pago inválida");
        }
        this.modalidadPago = limpia;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}