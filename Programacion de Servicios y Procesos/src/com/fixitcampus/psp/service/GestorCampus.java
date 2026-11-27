package com.fixitcampus.psp.service;

import com.fixitcampus.psp.model.Incidencia;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class GestorCampus {

    private static final String RUTA_LOG = "fixit_campus.log";
    private static final String RUTA_PANEL = "panel_conserjeria.txt";
    private static final DateTimeFormatter FECHA_HORA_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<Incidencia> incidencias = new ArrayList<>();
    private final AtomicInteger contadorIncidencias = new AtomicInteger(1);
    private final AtomicInteger contadorLogs = new AtomicInteger(1);
    private int contadorSinProteccion = 1;

    private final List<String> colaEventos = new ArrayList<>();
    private final Object monitorCola = new Object();
    private boolean activo = true;

    public String generarCodigoIncidencia() {
        return String.format("FIX-%03d", contadorIncidencias.getAndIncrement());
    }

    public String generarCodigoLogSeguro() {
        return String.format("LOG-%03d", contadorLogs.getAndIncrement());
    }

    public void reiniciarComparativa() {
        contadorSinProteccion = 1;
    }

    public String generarCodigoSinProteccion() {
        int numero = contadorSinProteccion;
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        contadorSinProteccion = numero + 1;
        return String.format("LOG-%03d", numero);
    }

    public synchronized void agregarIncidencia(Incidencia incidencia) {
        incidencias.add(incidencia);
    }

    public synchronized List<Incidencia> obtenerIncidencias() {
        return new ArrayList<>(incidencias);
    }

    public synchronized List<Incidencia> obtenerIncidenciasAbiertas() {
        List<Incidencia> abiertas = new ArrayList<>();
        for (Incidencia inc : incidencias) {
            if ("ABIERTA".equals(inc.getEstado())) {
                abiertas.add(inc);
            }
        }
        return abiertas;
    }

    public void registrarEvento(String evento) {
        String registro = generarCodigoLogSeguro() + " " + evento;
        synchronized (monitorCola) {
            colaEventos.add(registro);
            monitorCola.notify();
        }
    }

    public String esperarEvento() throws InterruptedException {
        synchronized (monitorCola) {
            while (colaEventos.isEmpty() && activo) {
                monitorCola.wait();
            }
            if (colaEventos.isEmpty()) {
                return null;
            }
            return colaEventos.remove(0);
        }
    }

    public void detenerLogger() {
        synchronized (monitorCola) {
            activo = false;
            monitorCola.notify();
        }
    }

    public synchronized void escribirEnLog(String linea) {
        String registro = "[" + LocalDateTime.now().format(FECHA_HORA_FMT) + "] " + linea + System.lineSeparator();
        try (FileWriter fw = new FileWriter(RUTA_LOG, true)) {
            fw.write(registro);
        } catch (IOException e) {
            System.out.println("Error al escribir en " + RUTA_LOG + ": " + e.getMessage());
        }
    }

    public synchronized void actualizarPanelConserjeria(String texto) {
        String linea = "[" + LocalTime.now().format(HORA_FMT) + "] " + texto + System.lineSeparator();
        try (FileWriter fw = new FileWriter(RUTA_PANEL, true)) {
            fw.write(linea);
        } catch (IOException e) {
            System.out.println("Error al escribir en " + RUTA_PANEL + ": " + e.getMessage());
        }
    }
}
