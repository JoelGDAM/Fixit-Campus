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

public class ImportadorExcelProveedores {

    public static void importarProveedores() {

        String ruta = "plantilla_proveedores.xlsx";

        String consulta = "SELECT COUNT(*) FROM proveedores WHERE cif = ?";

        String insertar = "INSERT INTO proveedores "
                + "(nombre, cif, email, telefono, direccion, "
                + "tipo_servicio, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobar =
                     conexion.prepareStatement(consulta);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Proveedores");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String nombre =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String cif =
                        formato.formatCellValue(fila.getCell(1)).trim();
                String email =
                        formato.formatCellValue(fila.getCell(2)).trim();
                String telefono =
                        formato.formatCellValue(fila.getCell(3)).trim();
                String direccion =
                        formato.formatCellValue(fila.getCell(4)).trim();
                String tipoServicio =
                        formato.formatCellValue(fila.getCell(5)).trim();
                String activo =
                        formato.formatCellValue(fila.getCell(6)).trim();

                if (nombre.isEmpty() || cif.isEmpty()) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": el nombre y el CIF son obligatorios.");
                    continue;
                }

                if (!activo.equals("0") && !activo.equals("1")) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": el campo activo debe ser 0 o 1.");
                    continue;
                }

                comprobar.setString(1, cif);

                try (ResultSet resultado = comprobar.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt(1) > 0) {
                        System.out.println("Error en la fila " + (i + 1)
                                + ": el CIF ya existe.");
                        continue;
                    }
                }

                sentencia.setString(1, nombre);
                sentencia.setString(2, cif);
                sentencia.setString(3, email);
                sentencia.setString(4, telefono);
                sentencia.setString(5, direccion);
                sentencia.setString(6, tipoServicio);
                sentencia.setInt(7, Integer.parseInt(activo));

                sentencia.executeUpdate();

                System.out.println("Proveedor importado: " + nombre);

                GestorLogs.registrarInfo(
                        "Proveedor importado correctamente: " + nombre
                );
            }

            System.out.println("Importación de proveedores finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar los proveedores.");

            GestorLogs.registrarError(
                    "Error durante la importación de proveedores.", e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importarProveedores();
    }
}