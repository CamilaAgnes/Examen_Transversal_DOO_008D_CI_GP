package cl.duoc.tecnorescate_grupo7.model;

public class Solicitante {
    private String codigo;
    private String nombre;
    private String correo;

    public Solicitante(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException("El código del solicitante debe ser como ENT-0001.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del solicitante es obligatorio.");
        }
        if (correo == null || !correo.contains("@") || !correo.contains(".")) {
            throw new IllegalArgumentException("El correo no tiene un formato válido.");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCodigo() { return codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    @Override
    public String toString() { return codigo + " - " + nombre; }
}