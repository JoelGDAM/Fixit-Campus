package com.fixitcampus.psp;

import com.fixitcampus.psp.concurrent.GeneradorInformes;
import com.fixitcampus.psp.concurrent.HiloLoggerSegundoPlano;
import com.fixitcampus.psp.concurrent.TareaNotificacionPanel;
import com.fixitcampus.psp.model.Incidencia;
import com.fixitcampus.psp.service.GestorCampus;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class Main {

    private static final GestorCampus gestor = new GestorCampus();
    private static final HiloLoggerSegundoPlano hiloLogger = new HiloLoggerSegundoPlano(gestor);
    private static final GeneradorInformes generador = new GeneradorInformes();

    private static class HiloRegistroCampus extends Thread {
        private final Incidencia incidencia;

        HiloRegistroCampus(Incidencia incidencia) {
            super("Registro-Campus");
            this.incidencia = incidencia;
        }

        @Override
        public void run() {
            if (incidencia.getEspacio().isBlank() || incidencia.getDescripcion().isBlank()) {
                System.out.println("[Registro] Datos incompletos, incidencia descartada.");
                return;
            }
            gestor.agregarIncidencia(incidencia);
            System.out.println("[Registro] Guardada en sistema: " + incidencia);
        }
    }

    public static void main(String[] args) {
        hiloLogger.start();

        try (Scanner sc = new Scanner(System.in)) {
            boolean salir = false;
            while (!salir) {
                System.out.println("\nFixIt Campus - Gestion de Averias");
                System.out.println("1. Registrar nueva averia");
                System.out.println("2. Asignar tecnico y tramitar averia");
                System.out.println("3. Generar informe y estadisticas");
                System.out.println("4. Prueba de carga: registro sin control vs con control");
                System.out.println("5. Salir");
                System.out.print("Elige una opcion: ");

                int opcion;
                try {
                    opcion = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Introduce un numero del 1 al 5.");
                    continue;
                }

                switch (opcion) {
                    case 1 -> registrarNuevaAveria(sc);
                    case 2 -> asignarYReparar(sc);
                    case 3 -> generarInformeYEstadisticas();
                    case 4 -> compararConcurrencia();
                    case 5 -> salir = true;
                    default -> System.out.println("Opcion no valida.");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            System.out.println("Error en tarea de informe: " + e.getMessage());
        } finally {
            hiloLogger.detener();
            try {
                hiloLogger.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            generador.apagar();
        }
    }

    private static void registrarNuevaAveria(Scanner sc) throws InterruptedException {
        System.out.print("Espacio (ej. Aula 204): ");
        String espacio = sc.nextLine().trim();
        System.out.print("Prioridad (URGENTE, ALTA, MEDIA, BAJA): ");
        String prioridad = sc.nextLine().trim().toUpperCase();
        System.out.print("Descripcion (ej. Proyector sin senal): ");
        String descripcion = sc.nextLine().trim();

        if (prioridad.isEmpty()) {
            prioridad = "MEDIA";
        }

        String codigo = gestor.generarCodigoIncidencia();
        Incidencia incidencia = new Incidencia(codigo, espacio, prioridad, descripcion);

        Thread h1 = new HiloRegistroCampus(incidencia);
        Thread h2 = new Thread(new TareaNotificacionPanel(gestor, incidencia), "Panel-Conserjeria");
        Thread h3 = new Thread(new Runnable() {
            @Override
            public void run() {
                gestor.registrarEvento("Nueva averia registrada: " + incidencia);
                System.out.println("[Auditoria] Evento enviado a fixit_campus.log para " + incidencia.getCodigo());
            }
        }, "Auditoria-Log");
        Thread h4 = new Thread(() -> {
            String plazo = switch (incidencia.getPrioridad()) {
                case "URGENTE" -> "Mismo dia";
                case "ALTA" -> "24h";
                case "MEDIA" -> "72h";
                default -> "5 dias";
            };
            gestor.registrarEvento("Plazo asignado a " + incidencia.getCodigo() + " (" + incidencia.getPrioridad() + "): " + plazo);
            System.out.println("[Prioridad] " + incidencia.getCodigo() + " -> Plazo objetivo: " + plazo);
        }, "Calculo-Plazo");

        h1.start();
        h2.start();
        h3.start();
        h4.start();

        h1.join();
        h2.join();
        h3.join();
        h4.join();
        Thread.sleep(250);
    }

    private static void asignarYReparar(Scanner sc) throws InterruptedException {
        List<Incidencia> abiertas = gestor.obtenerIncidenciasAbiertas();
        Incidencia objetivo;

        if (abiertas.isEmpty()) {
            objetivo = new Incidencia(gestor.generarCodigoIncidencia(), "Aula 101", "URGENTE", "Fallo en cuadro electrico");
            gestor.agregarIncidencia(objetivo);
            System.out.println("No habia averias abiertas. Creada averia de guardia: " + objetivo);
        } else {
            System.out.println("Incidencias ABIERTA disponibles:");
            for (int i = 0; i < abiertas.size(); i++) {
                System.out.println((i + 1) + ". " + abiertas.get(i));
            }
            System.out.print("Selecciona numero (Enter para la primera): ");
            String entrada = sc.nextLine().trim();
            int indice = 0;
            if (!entrada.isEmpty()) {
                try {
                    int elegido = Integer.parseInt(entrada) - 1;
                    if (elegido >= 0 && elegido < abiertas.size()) {
                        indice = elegido;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            objetivo = abiertas.get(indice);
        }

        Thread t1 = new Thread(() -> {
            boolean ok = objetivo.asignarTecnico("Carlos");
            System.out.println("Carlos intenta asignarse " + objetivo.getCodigo() + ": " + (ok ? "ASIGNADA" : "RECHAZADA (ya asignada a " + objetivo.getTecnicoAsignado() + ")"));
        });
        Thread t2 = new Thread(() -> {
            boolean ok = objetivo.asignarTecnico("Laura");
            System.out.println("Laura intenta asignarse " + objetivo.getCodigo() + ": " + (ok ? "ASIGNADA" : "RECHAZADA (ya asignada a " + objetivo.getTecnicoAsignado() + ")"));
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        Object monitorAutorizacion = new Object();
        Thread hiloTecnico = new Thread(() -> {
            gestor.escribirEnLog(gestor.generarCodigoLogSeguro() + " Inicio reparacion de " + objetivo.getCodigo() + " por " + objetivo.getTecnicoAsignado());

            synchronized (monitorAutorizacion) {
                try {
                    monitorAutorizacion.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            try {
                Thread.sleep(600);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            objetivo.setEstado("RESUELTA");
            gestor.registrarEvento("Incidencia " + objetivo.getCodigo() + " marcada como RESUELTA por " + objetivo.getTecnicoAsignado());
        }, "Tecnico-Reparacion");

        System.out.println("Estado del tecnico: " + hiloTecnico.getState());

        synchronized (gestor) {
            hiloTecnico.start();
            System.out.println("Estado del tecnico: " + hiloTecnico.getState());
            Thread.sleep(150);
            System.out.println("Estado del tecnico: " + hiloTecnico.getState());
        }

        Thread.sleep(150);
        System.out.println("Estado del tecnico: " + hiloTecnico.getState());

        synchronized (monitorAutorizacion) {
            monitorAutorizacion.notify();
        }

        Thread.sleep(150);
        System.out.println("Estado del tecnico: " + hiloTecnico.getState());

        hiloTecnico.join();
        Thread.sleep(200);
        System.out.println("Estado del tecnico: " + hiloTecnico.getState());
        System.out.println(objetivo);
    }

    private static void generarInformeYEstadisticas() throws InterruptedException, ExecutionException {
        System.out.println("Generando informe y estadisticas...");
        Future<String> fEstadisticas = generador.analizarLog();
        Future<String> fInforme = generador.generarArchivoInforme(gestor.obtenerIncidencias());

        System.out.println(fEstadisticas.get());
        System.out.println(fInforme.get());
        System.out.println("El archivo informe_fixit.txt ya esta creado en disco y listo para abrir.");
    }

    private static void compararConcurrencia() throws InterruptedException {
        gestor.reiniciarComparativa();

        System.out.println("Sin proteccion (10 hilos leyendo/escribiendo contador normal):");
        Thread[] sinProteccion = new Thread[10];
        for (int i = 0; i < sinProteccion.length; i++) {
            sinProteccion[i] = new Thread(() -> {
                System.out.println("Sin proteccion -> " + gestor.generarCodigoSinProteccion());
            });
            sinProteccion[i].start();
        }
        for (Thread h : sinProteccion) {
            h.join();
        }

        System.out.println("Con AtomicInteger (10 hilos concurrentes):");
        Thread[] conProteccion = new Thread[10];
        for (int i = 0; i < conProteccion.length; i++) {
            conProteccion[i] = new Thread(() -> {
                System.out.println("AtomicInteger -> " + gestor.generarCodigoLogSeguro());
            });
            conProteccion[i].start();
        }
        for (Thread h : conProteccion) {
            h.join();
        }
    }
}
