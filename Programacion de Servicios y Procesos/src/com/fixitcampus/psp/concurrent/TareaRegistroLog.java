package com.fixitcampus.psp.concurrent;

import com.fixitcampus.psp.model.AlertaIncidencia;

public class TareaRegistroLog implements Runnable {

    private final AlertaIncidencia alerta;

    public TareaRegistroLog(AlertaIncidencia alerta) {
        this.alerta = alerta;
    }

    @Override
    public void run() {
        System.out.println("[LOG] Alerta registrada: " + alerta);
    }
}
