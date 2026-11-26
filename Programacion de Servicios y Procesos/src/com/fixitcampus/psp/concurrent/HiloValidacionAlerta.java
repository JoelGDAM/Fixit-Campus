package com.fixitcampus.psp.concurrent;

import com.fixitcampus.psp.model.AlertaIncidencia;

public class HiloValidacionAlerta extends Thread {

    private final AlertaIncidencia alerta;

    public HiloValidacionAlerta(AlertaIncidencia alerta) {
        super("Validacion");
        this.alerta = alerta;
    }

    @Override
    public void run() {
        if (alerta.getEspacio().isBlank() || alerta.getDescripcion().isBlank()) {
            System.out.println("[" + alerta.getCodigo() + "] Alerta rechazada");
            return;
        }
        alerta.setEstado(AlertaIncidencia.EN_PROCESO);
        System.out.println("[" + alerta.getCodigo() + "] Validacion correcta en " + alerta.getEspacio());
    }
}
