package com.mycompany.lappresta;

public class Equipo {

    private String codigo;
    private String tipo;
    private String descripcion;
    private String estado;
    private String nombre;
    
    private boolean disponible;

    public Equipo(String codigo, String tipo, String descripcion, String estado) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.estado = estado;
    }
    
    public Equipo() {
    }
    
      public Equipo(String codigo, String nombre, boolean disponible) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.disponible = disponible;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}