package com.fixitcampus.excel;

import com.fixitcampus.database.ConexionBD;
import com.fixitcampus.logs.GestorLogs;

import org.apache.poi.ss.usermodel.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ImportadorExcelHistorial {

    public static void importarHistorial() {

        String ruta = "plantilla_historial_estados.xlsx";

        String consulta = "SELECT "
                + "(SELECT COUNT(*) FROM incidencias WHERE id_incidencia = ?) "
                + "AS incidencia, "
                + "(SELECT COUNT(*) FROM usuarios WHERE id_usuario = ?) "
                + "AS usuario";

        String insertar = "INSERT INTO historial_estados "
                + "(id_incidencia, estado_anterior, estado_nuevo, id_usuario) "
                + "VALUES (?, ?, ?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobar =
                     conexion.prepareStatement(consulta);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Historial Estados");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String incidencia =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String estadoAnterior =
                        formato.formatCellValue(fila.getCell(1)).trim();
                String estadoNuevo =
                        formato.formatCellValue(fila.getCell(2)).trim();
                String usuario =
                        formato.formatCellValue(fila.getCell(3)).trim();

                if (incidencia.isEmpty() || estadoNuevo.isEmpty()
                        || usuario.isEmpty()) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": faltan campos obligatorios.");
                    continue;
                }

                int idIncidencia;
                int idUsuario;

                try {
                    idIncidencia = Integer.parseInt(incidencia);
                    idUsuario = Integer.parseInt(usuario);

                    if (idIncidencia <= 0 || idUsuario <= 0) {
                        throw new NumberFormatException();
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": los identificadores deben ser positivos.");
                    continue;
                }

                if (!estadoNuevo.equalsIgnoreCase("ABIERTA")
                        && !estadoNuevo.equalsIgnoreCase("EN CURSO")
                        && !estadoNuevo.equalsIgnoreCase("RESUELTA")) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": el estado nuevo no es válido.");
                    continue;
                }

                if (!estadoAnterior.isEmpty()
                        && !estadoAnterior.equalsIgnoreCase("ABIERTA")
                        && !estadoAnterior.equalsIgnoreCase("EN CURSO")
                        && !estadoAnterior.equalsIgnoreCase("RESUELTA")) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": el estado anterior no es válido.");
                    continue;
                }

                comprobar.setInt(1, idIncidencia);
                comprobar.setInt(2, idUsuario);

                try (ResultSet resultado = comprobar.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt("incidencia") == 0
                            || resultado.getInt("usuario") == 0) {
                        System.out.println("Error en la fila " + (i + 1)
                                + ": la incidencia o el usuario no existe.");
                        continue;
                    }
                }

                sentencia.setInt(1, idIncidencia);

                if (estadoAnterior.isEmpty()) {
                    sentencia.setNull(2, java.sql.Types.VARCHAR);
                } else {
                    sentencia.setString(2, estadoAnterior);
                }

                sentencia.setString(3, estadoNuevo);
                sentencia.setInt(4, idUsuario);
                sentencia.executeUpdate();

                System.out.println("Cambio de estado importado correctamente.");

                GestorLogs.registrarInfo(
                        "Historial importado para la incidencia "
                                + idIncidencia
                );
            }

            System.out.println("Importación del historial finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar el historial.");

            GestorLogs.registrarError(
                    "Error durante la importación del historial.", e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importarHistorial();
    }
}