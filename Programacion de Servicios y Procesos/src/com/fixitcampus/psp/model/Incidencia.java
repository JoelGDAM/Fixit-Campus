package com.fixitcampus.psp.model;

public class Incidencia {

    private final String codigo;
    private final String espacio;
    private final String prioridad;
    private final String descripcion;
    private String estado;
    private String tecnicoAsignado;

    public Incidencia(String codigo, String espacio, String prioridad, String descripcion) {
        this.codigo = codigo;
        this.espacio = espacio;
        this.prioridad = prioridad;
        this.descripcion = descripcion;
        this.estado = "ABIERTA";
        this.tecnicoAsignado = null;
    }

    public synchronized boolean asignarTecnico(String tecnico) {
        if (tecnicoAsignado == null && "ABIERTA".equals(estado)) {
            this.tecnicoAsignado = tecnico;
            this.estado = "EN CURSO";
            return true;
        }
        return false;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEspacio() {
        return espacio;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public synchronized String getEstado() {
        return estado;
    }

    public synchronized void setEstado(String estado) {
        this.estado = estado;
    }

    public synchronized String getTecnicoAsignado() {
        return tecnicoAsignado;
    }

    @Override
    public String toString() {
        String tecnico = (tecnicoAsignado != null) ? tecnicoAsignado : "Sin asignar";
        return codigo + " [" + estado + "] " + espacio + " (" + prioridad + ") - " + descripcion + " | Tecnico: " + tecnico;
    }
}
