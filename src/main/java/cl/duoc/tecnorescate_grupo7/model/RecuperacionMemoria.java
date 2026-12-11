package cl.duoc.tecnorescate_grupo7.model;

public class RecuperacionMemoria extends OrdenRecuperacion {
    private String medio;
    private String entrega;

    public RecuperacionMemoria(int id, String codigo, String descripcion, int cantidadEquipos,
                               String estado, Solicitante solicitante, String medio, String entrega) {
        super(id, codigo, descripcion, cantidadEquipos, estado, solicitante);
        if (!"USB".equals(medio) && !"SD".equals(medio)) {
            throw new IllegalArgumentException("El medio debe ser USB o SD.");
        }
        if (!"Digital".equals(entrega) && !"Copia fisica".equals(entrega)) {
            throw new IllegalArgumentException("La entrega debe ser Digital o Copia fisica.");
        }
        this.medio = medio;
        this.entrega = entrega;
    }

    @Override
    public double calcularValor() {
        int tarifaMedio = medio.equals("SD") ? 3500 : 2000;
        int recargo = entrega.equals("Copia fisica") ? 500 : 0;
        return getCantidadEquipos() * (tarifaMedio + recargo);
    }

    @Override
    public String getTipo() { return "RecuperacionMemoria"; }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | Memoria " + medio + " | Entrega " + entrega
                + " | " + getCantidadEquipos() + " equipo(s) | " + getNombreSolicitante();
    }

    public String getMedio() { return medio; }
    public void setMedio(String medio) { this.medio = medio; }

    public String getEntrega() { return entrega; }
    public void setEntrega(String entrega) { this.entrega = entrega; }
}