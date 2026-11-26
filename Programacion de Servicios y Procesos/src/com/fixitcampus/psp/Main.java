package com.fixitcampus.psp;

import com.fixitcampus.psp.concurrent.CicloVidaAlerta;
import com.fixitcampus.psp.concurrent.HiloValidacionAlerta;
import com.fixitcampus.psp.concurrent.ServicioCorreoTecnico;
import com.fixitcampus.psp.concurrent.TareaRegistroLog;
import com.fixitcampus.psp.model.AlertaIncidencia;
import com.fixitcampus.psp.service.GestorAlertas;

import java.util.Scanner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class Main {

    private static final GestorAlertas gestor = new GestorAlertas();
    private static final ServicioCorreoTecnico correo = new ServicioCorreoTecnico();

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            boolean salir = false;

            while (!salir) {
                System.out.println();
                System.out.println("FixIt Campus - Alertas urgentes");
                System.out.println("1. Simular alertas");
                System.out.println("2. Enviar correos");
                System.out.println("3. Ver estados de un hilo");
                System.out.println("4. Salir");
                System.out.print("Opcion: ");

                int opcion = leerOpcion(sc);

                try {
                    switch (opcion) {
                        case 1 -> simularAlertas();
                        case 2 -> enviarCorreos();
                        case 3 -> new CicloVidaAlerta().demostrarCicloCompleto();
                        case 4 -> salir = true;
                        default -> System.out.println("Opcion no valida");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Operacion interrumpida");
                } catch (ExecutionException e) {
                    System.out.println("Error en la tarea: " + e.getMessage());
                }

                if (!salir) {
                    System.out.println("Pulsa ENTER para continuar...");
                    sc.nextLine();
                }
            }
        } finally {
            correo.apagar();
        }

        System.out.println("Hasta luego.");
    }

    private static int leerOpcion(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void simularAlertas() throws InterruptedException {
        AlertaIncidencia alerta = gestor.crearAlerta("Aula 101", "Electricidad", "Corte electrico");
        System.out.println("Alerta creada: " + alerta);

        String[] codigos = new String[3];
        codigos[0] = alerta.getCodigo();

        Thread[] hilos = new Thread[4];
        hilos[0] = new HiloValidacionAlerta(alerta);
        hilos[1] = new Thread(new TareaRegistroLog(alerta), "Registro-log");
        hilos[2] = new Thread(new Runnable() {
            @Override
            public void run() {
                codigos[1] = gestor.generarCodigo();
                gestor.registrarEnPanelConserjeria("Nueva alerta " + codigos[1] + " en " + alerta.getEspacio());
            }
        }, "Panel");
        hilos[3] = new Thread(() -> {
            codigos[2] = gestor.generarCodigo();
            System.out.println("[" + codigos[2] + "] Repuestos disponibles para " + alerta.getCategoria());
        }, "Repuestos");

        for (Thread hilo : hilos) {
            hilo.start();
        }
        for (Thread hilo : hilos) {
            hilo.join();
        }

        System.out.println("Codigos generados: " + String.join(", ", codigos));
        System.out.println("Total de alertas: " + gestor.getTotalAlertas());
    }

    private static void enviarCorreos() throws InterruptedException, ExecutionException {
        AlertaIncidencia a1 = gestor.crearAlerta("Bano", "Fontaneria", "Fuga de agua");
        AlertaIncidencia a2 = gestor.crearAlerta("Laboratorio A", "Informatica", "Fallo del servidor");

        Future<String> f1 = correo.enviarCorreoTecnico(a1);
        Future<String> f2 = correo.enviarCorreoTecnico(a2);

        System.out.println("isDone() al enviar: " + f1.isDone());
        Thread.sleep(300);
        System.out.println("isDone() tras 300 ms: " + f1.isDone());
        System.out.println(f1.get());
        System.out.println(f2.get());
        System.out.println("isDone() tras get(): " + f1.isDone());
    }
}
