package com.fixitcampus.psp.model;

public class AlertaIncidencia {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String EN_PROCESO = "EN PROCESO";

    private final String codigo;
    private final String espacio;
    private final String categoria;
    private final String descripcion;
    private String estado;

    public AlertaIncidencia(String codigo, String espacio, String categoria, String descripcion) {
        this.codigo = codigo;
        this.espacio = espacio;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.estado = PENDIENTE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEspacio() {
        return espacio;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "[" + codigo + "] " + espacio + " | " + categoria + " | " + estado + " | " + descripcion;
    }
}
