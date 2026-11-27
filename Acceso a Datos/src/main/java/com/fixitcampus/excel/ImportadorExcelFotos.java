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

public class ImportadorExcelFotos {

    public static void importarFotos() {

        String ruta = "plantilla_fotos.xlsx";

        String consulta = "SELECT "
                + "(SELECT COUNT(*) FROM incidencias WHERE id_incidencia = ?) "
                + "AS incidencia, "
                + "(SELECT COUNT(*) FROM usuarios WHERE id_usuario = ?) "
                + "AS usuario";

        String insertar = "INSERT INTO fotos "
                + "(id_incidencia, id_usuario, nombre_archivo, ruta_archivo) "
                + "VALUES (?, ?, ?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobar =
                     conexion.prepareStatement(consulta);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Fotos");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String incidencia =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String usuario =
                        formato.formatCellValue(fila.getCell(1)).trim();
                String nombre =
                        formato.formatCellValue(fila.getCell(2)).trim();
                String rutaFoto =
                        formato.formatCellValue(fila.getCell(3)).trim();

                if (incidencia.isEmpty() || usuario.isEmpty()
                        || nombre.isEmpty() || rutaFoto.isEmpty()) {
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
                sentencia.setInt(2, idUsuario);
                sentencia.setString(3, nombre);
                sentencia.setString(4, rutaFoto);
                sentencia.executeUpdate();

                System.out.println("Foto importada correctamente: " + nombre);

                GestorLogs.registrarInfo(
                        "Foto importada para la incidencia " + idIncidencia
                );
            }

            System.out.println("Importación de fotos finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar las fotos.");

            GestorLogs.registrarError(
                    "Error durante la importación de fotos.", e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importarFotos();
    }
}