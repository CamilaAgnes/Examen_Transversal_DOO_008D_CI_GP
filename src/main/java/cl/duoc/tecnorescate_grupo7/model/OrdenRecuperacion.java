package cl.duoc.tecnorescate_grupo7.model;

public abstract class OrdenRecuperacion implements Resumible {
    private int id;
    private String codigo;
    private String descripcion;
    private int cantidadEquipos;
    private String estado;
    private Solicitante solicitante;

    public OrdenRecuperacion(int id, String codigo, String descripcion, int cantidadEquipos,
                             String estado, Solicitante solicitante) {
        if (codigo == null || !codigo.matches("REC-\\d{4}")) {
            throw new IllegalArgumentException("El código debe ser REC- seguido de 4 dígitos.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        if (cantidadEquipos < 1 || cantidadEquipos > 100) {
            throw new IllegalArgumentException("La cantidad de equipos debe estar entre 1 y 100.");
        }
        if (solicitante == null) {
            throw new IllegalArgumentException("Debe seleccionar un solicitante.");
        }
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadEquipos = cantidadEquipos;
        this.estado = estado;
        this.solicitante = solicitante;
    }
    public abstract double calcularValor();
    public abstract String getTipo();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCantidadEquipos() { return cantidadEquipos; }
    public void setCantidadEquipos(int cantidadEquipos) {
        if (cantidadEquipos >= 1 && cantidadEquipos <= 100) {
            this.cantidadEquipos = cantidadEquipos;
        }
    }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Solicitante getSolicitante() { return solicitante; }
    public void setSolicitante(Solicitante solicitante) { this.solicitante = solicitante; }
    public String getNombreSolicitante() { return solicitante.getNombre(); }
}