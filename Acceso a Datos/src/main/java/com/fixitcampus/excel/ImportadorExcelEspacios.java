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

public class ImportadorExcelEspacios {

    public static void importarEspacios() {

        String ruta = "plantilla_espacios.xlsx";

        String consulta = "SELECT COUNT(*) FROM espacios WHERE nombre = ?";

        String insertar = "INSERT INTO espacios "
                + "(nombre, tipo, planta, descripción) "
                + "VALUES (?, ?, ?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobar =
                     conexion.prepareStatement(consulta);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Espacios");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String nombre =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String tipo =
                        formato.formatCellValue(fila.getCell(1)).trim();
                String planta =
                        formato.formatCellValue(fila.getCell(2)).trim();
                String descripcion =
                        formato.formatCellValue(fila.getCell(3)).trim();

                if (nombre.isEmpty() || tipo.isEmpty()
                        || planta.isEmpty()) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": faltan campos obligatorios.");
                    continue;
                }

                comprobar.setString(1, nombre);

                try (ResultSet resultado = comprobar.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt(1) > 0) {
                        System.out.println("Error en la fila " + (i + 1)
                                + ": el espacio ya existe.");
                        continue;
                    }
                }

                sentencia.setString(1, nombre);
                sentencia.setString(2, tipo);
                sentencia.setString(3, planta);
                sentencia.setString(4, descripcion);

                sentencia.executeUpdate();

                System.out.println("Espacio insertado: " + nombre);

                GestorLogs.registrarInfo(
                        "Espacio importado correctamente: " + nombre
                );
            }

            System.out.println("Importación de espacios finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar los espacios.");

            GestorLogs.registrarError(
                    "Error durante la importación de espacios.", e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importarEspacios();
    }
}