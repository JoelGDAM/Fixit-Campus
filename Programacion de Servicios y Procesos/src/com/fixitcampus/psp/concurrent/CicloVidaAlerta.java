package com.fixitcampus.psp.concurrent;

public class CicloVidaAlerta {

    private final Object cerrojo = new Object();
    private boolean confirmado = false;
    private volatile boolean puedeContinuar = false;

    public void demostrarCicloCompleto() throws InterruptedException {
        puedeContinuar = false;
        synchronized (cerrojo) {
            confirmado = false;
        }

        Thread hilo = new Thread(this::tramitar, "Tramitacion");
        System.out.println("Estado del hilo: " + hilo.getState());
        hilo.start();

        esperarEstado(hilo, Thread.State.RUNNABLE);
        puedeContinuar = true;

        esperarEstado(hilo, Thread.State.TIMED_WAITING);

        synchronized (cerrojo) {
            esperarEstado(hilo, Thread.State.BLOCKED);
        }

        esperarEstado(hilo, Thread.State.WAITING);

        synchronized (cerrojo) {
            confirmado = true;
            cerrojo.notifyAll();
        }

        hilo.join(5000);
        System.out.println("Estado del hilo: " + hilo.getState());
    }

    private void tramitar() {
        while (!puedeContinuar) {
            Thread.onSpinWait();
        }

        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        synchronized (cerrojo) {
            while (!confirmado) {
                try {
                    // wait() libera el monitor hasta que otro hilo llama a notify().
                    cerrojo.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    private void esperarEstado(Thread hilo, Thread.State estado) throws InterruptedException {
        long limite = System.currentTimeMillis() + 5000;
        while (hilo.getState() != estado && System.currentTimeMillis() < limite) {
            Thread.sleep(10);
        }
        System.out.println("Estado del hilo: " + hilo.getState());
    }
}
