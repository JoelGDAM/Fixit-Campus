package com.fixitcampus.excel;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ValidadorExcel {

    public static String validarIncidencia(
            String codigo,
            String fecha,
            String descripcion,
            String prioridad,
            String estado,
            String usuario,
            String espacio,
            String categoria) {

        if (codigo.isEmpty() || fecha.isEmpty()
                || descripcion.isEmpty() || prioridad.isEmpty()
                || estado.isEmpty() || usuario.isEmpty()
                || espacio.isEmpty() || categoria.isEmpty()) {

            return "Hay campos obligatorios vacíos.";
        }

        try {
            LocalDate.parse(fecha);
        } catch (DateTimeParseException e) {
            return "La fecha no tiene un formato válido.";
        }

        if (!prioridad.equalsIgnoreCase("Alta")
                && !prioridad.equalsIgnoreCase("Media")
                && !prioridad.equalsIgnoreCase("Baja")) {

            return "La prioridad no es válida.";
        }

        if (!estado.equalsIgnoreCase("ABIERTA")
                && !estado.equalsIgnoreCase("EN CURSO")
                && !estado.equalsIgnoreCase("RESUELTA")) {

            return "El estado no es válido.";
        }

        try {
            if (Integer.parseInt(usuario) <= 0
                    || Integer.parseInt(espacio) <= 0
                    || Integer.parseInt(categoria) <= 0) {

                return "Los identificadores deben ser positivos.";
            }

        } catch (NumberFormatException e) {
            return "Los identificadores deben ser números.";
        }

        return "";
    }
}