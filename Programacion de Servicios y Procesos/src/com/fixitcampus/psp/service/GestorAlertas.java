package com.fixitcampus.psp.service;

import com.fixitcampus.psp.model.AlertaIncidencia;
import java.util.concurrent.atomic.AtomicInteger;

public class GestorAlertas {

    private final AtomicInteger contador = new AtomicInteger(1);

    public AlertaIncidencia crearAlerta(String espacio, String categoria, String descripcion) {
        return new AlertaIncidencia(generarCodigo(), espacio, categoria, descripcion);
    }

    public String generarCodigo() {
        return String.format("FIX-%03d", contador.getAndIncrement());
    }

    public int getTotalAlertas() {
        return contador.get() - 1;
    }

    // synchronized: solo un hilo puede escribir en el panel a la vez
    public synchronized void registrarEnPanelConserjeria(String mensaje) {
        System.out.println("[PANEL] " + mensaje);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
