package com.fixitcampus.psp.concurrent;

import com.fixitcampus.psp.model.Incidencia;
import com.fixitcampus.psp.service.GestorCampus;

public class TareaNotificacionPanel implements Runnable {

    private final GestorCampus gestor;
    private final Incidencia incidencia;

    public TareaNotificacionPanel(GestorCampus gestor, Incidencia incidencia) {
        this.gestor = gestor;
        this.incidencia = incidencia;
    }

    @Override
    public void run() {
        String aviso = incidencia.getCodigo() + " [" + incidencia.getPrioridad() + "] "
                + incidencia.getEspacio() + " - " + incidencia.getDescripcion();
        gestor.actualizarPanelConserjeria(aviso);
        gestor.registrarEvento("Aviso publicado en panel_conserjeria.txt: " + aviso);
        System.out.println("[Panel Conserjeria] Escrito en panel_conserjeria.txt -> " + aviso);
    }
}
