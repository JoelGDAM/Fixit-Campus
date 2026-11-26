package com.fixitcampus.psp.concurrent;

import com.fixitcampus.psp.model.AlertaIncidencia;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ServicioCorreoTecnico {

    private final ExecutorService pool = Executors.newFixedThreadPool(2);

    public Future<String> enviarCorreoTecnico(AlertaIncidencia alerta) {
        Callable<String> tarea = () -> {
            Thread.sleep(800);
            return "Correo enviado correctamente para " + alerta.getCodigo();
        };
        return pool.submit(tarea);
    }

    public void apagar() {
        pool.shutdown();
    }
}
