package cl.duoc.tecnorescate_grupo7.model;

public abstract class OrdenRecuperacion {
    private  String codigo;
    private  String descripcion;
    private  int cantidad_de_equipos;
    private  String estado;
    private  Solicitante solicitante;

    public OrdenRecuperacion() {
    }

    public OrdenRecuperacion(String codigo, Solicitante solicitante, int cantidad_de_equipos, String descripcion, String estado) {
        this.codigo = codigo;
        this.solicitante = solicitante;
        this.cantidad_de_equipos = cantidad_de_equipos;
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        this.solicitante = solicitante;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidad_de_equipos() {
        return cantidad_de_equipos;
    }

    public void setCantidad_de_equipos(int cantidad_de_equipos) {
        this.cantidad_de_equipos = cantidad_de_equipos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "OrdenRecuperacion{" +
                "codigo='" + codigo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", cantidad_de_equipos=" + cantidad_de_equipos +
                ", estado='" + estado + '\'' +
                ", solicitante=" + solicitante +
                '}';
    }

    public  abstract  double  calcularValor();
}
