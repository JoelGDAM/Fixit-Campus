package com.fixitcampus.psp.concurrent;

import com.fixitcampus.psp.service.GestorCampus;

public class HiloLoggerSegundoPlano extends Thread {

    private final GestorCampus gestor;

    public HiloLoggerSegundoPlano(GestorCampus gestor) {
        super("Logger-Segundo-Plano");
        this.gestor = gestor;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String evento = gestor.esperarEvento();
                if (evento == null) {
                    break;
                }
                gestor.escribirEnLog(evento);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void detener() {
        gestor.detenerLogger();
    }
}
