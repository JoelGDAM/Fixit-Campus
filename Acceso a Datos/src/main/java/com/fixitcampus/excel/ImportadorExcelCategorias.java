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

public class ImportadorExcelCategorias {

    public static void importarCategorias() {

        String ruta = "plantilla_categorias.xlsx";

        String consulta = "SELECT COUNT(*) FROM categorias WHERE nombre = ?";

        String insertar = "INSERT INTO categorias "
                + "(nombre, descripcion) VALUES (?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobar =
                     conexion.prepareStatement(consulta);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Categorias");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String nombre =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String descripcion =
                        formato.formatCellValue(fila.getCell(1)).trim();

                if (nombre.isEmpty()) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": el nombre es obligatorio.");
                    continue;
                }

                comprobar.setString(1, nombre);

                try (ResultSet resultado = comprobar.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt(1) > 0) {
                        System.out.println("Error en la fila " + (i + 1)
                                + ": la categoría ya existe.");
                        continue;
                    }
                }

                sentencia.setString(1, nombre);
                sentencia.setString(2, descripcion);
                sentencia.executeUpdate();

                System.out.println("Categoría insertada: " + nombre);

                GestorLogs.registrarInfo(
                        "Categoría importada correctamente: " + nombre
                );
            }

            System.out.println("Importación de categorías finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar las categorías.");

            GestorLogs.registrarError(
                    "Error durante la importación de categorías.", e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importarCategorias();
    }
}