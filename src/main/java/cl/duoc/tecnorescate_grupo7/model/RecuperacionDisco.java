package cl.duoc.tecnorescate_grupo7.model;

public class RecuperacionDisco extends OrdenRecuperacion {
    private int gigabytes;
    private String prioridad;

    public RecuperacionDisco(int id, String codigo, String descripcion, int cantidadEquipos,
                             String estado, Solicitante solicitante, int gigabytes, String prioridad) {
        super(id, codigo, descripcion, cantidadEquipos, estado, solicitante);
        if (gigabytes < 1 || gigabytes > 500) {
            throw new IllegalArgumentException("Los gigabytes deben estar entre 1 y 500.");
        }
        if (!"Normal".equals(prioridad) && !"Urgente".equals(prioridad)) {
            throw new IllegalArgumentException("La prioridad debe ser Normal o Urgente.");
        }
        this.gigabytes = gigabytes;
        this.prioridad = prioridad;
    }

    @Override
    public double calcularValor() {
        int tarifa = prioridad.equals("Urgente") ? 150 : 50;
        return getCantidadEquipos() * gigabytes * tarifa;
    }

    @Override
    public String getTipo() { return "RecuperacionDisco"; }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | Disco " + gigabytes + " GB | Prioridad " + prioridad
                + " | " + getCantidadEquipos() + " equipo(s) | " + getNombreSolicitante();
    }

    public int getGigabytes() { return gigabytes; }
    public void setGigabytes(int gigabytes) {
        if (gigabytes >= 1 && gigabytes <= 500) {
            this.gigabytes = gigabytes;
        }
    }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }
}