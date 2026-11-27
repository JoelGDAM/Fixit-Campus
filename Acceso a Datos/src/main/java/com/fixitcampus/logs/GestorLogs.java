package com.fixitcampus.logs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class GestorLogs {

    private static final Logger LOGGER =
            Logger.getLogger(GestorLogs.class.getName());

    static {
        try {
            Path carpetaLogs = Path.of("logs");
            System.out.println("Ruta de logs: " + carpetaLogs.toAbsolutePath());

            Files.createDirectories(carpetaLogs);

            FileHandler archivo = new FileHandler(
                    carpetaLogs.resolve("fixitcampus.log").toString(),
                    true
            );

            archivo.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(archivo);
            LOGGER.setUseParentHandlers(false);

        } catch (IOException e) {
            System.out.println("No se pudo crear el archivo de logs.");
            e.printStackTrace();
        }
    }

    public static void registrarInfo(String mensaje) {
        LOGGER.info(mensaje);
    }

    public static void registrarError(String mensaje, Exception e) {
        LOGGER.severe(mensaje);
        LOGGER.severe(e.toString());
    }
}