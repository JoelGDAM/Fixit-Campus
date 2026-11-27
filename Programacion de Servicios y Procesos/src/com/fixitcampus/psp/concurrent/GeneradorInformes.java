package com.fixitcampus.psp.concurrent;

import com.fixitcampus.psp.model.Incidencia;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class GeneradorInformes {

    private static final Path RUTA_LOG = Path.of("fixit_campus.log");
    private static final String RUTA_INFORME = "informe_fixit.txt";
    private final ExecutorService pool = Executors.newFixedThreadPool(2);

    public Future<String> analizarLog() {
        Callable<String> tarea = () -> {
            if (!Files.exists(RUTA_LOG)) {
                return "Estadisticas log: 0 eventos registrados, 0 incidencias URGENTE.";
            }
            List<String> lineas = Files.readAllLines(RUTA_LOG);
            int urgentes = 0;
            for (String linea : lineas) {
                if (linea.contains("URGENTE")) {
                    urgentes++;
                }
            }
            return "Estadisticas log: " + lineas.size() + " eventos registrados, " + urgentes + " menciones URGENTE.";
        };
        return pool.submit(tarea);
    }

    public Future<String> generarArchivoInforme(List<Incidencia> incidencias) {
        Callable<String> tarea = () -> {
            int abiertas = 0;
            int enCurso = 0;
            int resueltas = 0;
            for (Incidencia inc : incidencias) {
                switch (inc.getEstado()) {
                    case "ABIERTA" -> abiertas++;
                    case "EN CURSO" -> enCurso++;
                    case "RESUELTA" -> resueltas++;
                }
            }

            long totalEventos = Files.exists(RUTA_LOG) ? Files.readAllLines(RUTA_LOG).size() : 0;
            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            StringBuilder sb = new StringBuilder();
            sb.append("INFORME FIXIT CAMPUS - ").append(fecha).append(System.lineSeparator());
            sb.append("Total incidencias: ").append(incidencias.size()).append(System.lineSeparator());
            sb.append("ABIERTA: ").append(abiertas)
              .append(" | EN CURSO: ").append(enCurso)
              .append(" | RESUELTA: ").append(resueltas).append(System.lineSeparator());
            sb.append("Eventos en fixit_campus.log: ").append(totalEventos).append(System.lineSeparator());
            sb.append("Listado de incidencias:").append(System.lineSeparator());
            for (Incidencia inc : incidencias) {
                sb.append("- ").append(inc).append(System.lineSeparator());
            }

            try (FileWriter fw = new FileWriter(RUTA_INFORME, false)) {
                fw.write(sb.toString());
            } catch (IOException e) {
                return "Error al crear " + RUTA_INFORME + ": " + e.getMessage();
            }
            return "Informe generado en " + RUTA_INFORME + " (" + incidencias.size() + " incidencias).";
        };
        return pool.submit(tarea);
    }

    public void apagar() {
        pool.shutdown();
    }
}
