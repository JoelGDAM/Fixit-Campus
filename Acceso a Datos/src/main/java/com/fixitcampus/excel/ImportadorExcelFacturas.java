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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ImportadorExcelFacturas {

    public static void importarFacturas() {

        String ruta = "plantilla_facturas.xlsx";

        String consulta = "SELECT "
                + "(SELECT COUNT(*) FROM proveedores WHERE id_proveedor = ?) "
                + "AS proveedor, "
                + "(SELECT COUNT(*) FROM incidencias WHERE id_incidencia = ?) "
                + "AS incidencia";

        String insertar = "INSERT INTO facturas "
                + "(id_proveedor, id_incidencia, numero_factura, "
                + "fecha_emision, fecha_vencimiento, base_imponible, iva, total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobar =
                     conexion.prepareStatement(consulta);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Facturas");

            if (hoja == null) {
                System.out.println(
                        "Error: no se encuentra la hoja Facturas."
                );
                return;
            }

            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String proveedor =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String incidencia =
                        formato.formatCellValue(fila.getCell(1)).trim();
                String numero =
                        formato.formatCellValue(fila.getCell(2)).trim();

                String fechaEmision = obtenerFecha(fila.getCell(3));
                String fechaVencimiento = obtenerFecha(fila.getCell(4));

                String base =
                        formato.formatCellValue(fila.getCell(5)).trim();
                String iva =
                        formato.formatCellValue(fila.getCell(6)).trim();
                String total =
                        formato.formatCellValue(fila.getCell(7)).trim();

                if (proveedor.isEmpty() || numero.isEmpty()
                        || fechaEmision.isEmpty() || base.isEmpty()
                        || iva.isEmpty() || total.isEmpty()) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": faltan campos obligatorios.");
                    continue;
                }

                int idProveedor;
                Integer idIncidencia = null;
                double baseImponible;
                double porcentajeIva;
                double importeTotal;

                try {
                    idProveedor = Integer.parseInt(proveedor);

                    if (!incidencia.isEmpty()) {
                        idIncidencia = Integer.parseInt(incidencia);
                    }

                    baseImponible = Double.parseDouble(
                            base.replace(",", ".")
                    );

                    porcentajeIva = Double.parseDouble(
                            iva.replace(",", ".")
                    );

                    importeTotal = Double.parseDouble(
                            total.replace(",", ".")
                    );

                    if (idProveedor <= 0
                            || (idIncidencia != null && idIncidencia <= 0)
                            || baseImponible < 0
                            || porcentajeIva < 0
                            || importeTotal < 0) {
                        throw new NumberFormatException();
                    }

                } catch (NumberFormatException e) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": hay identificadores o importes no válidos.");
                    continue;
                }

                try {
                    fechaEmision = convertirFecha(fechaEmision);

                    if (!fechaVencimiento.isEmpty()) {
                        fechaVencimiento =
                                convertirFecha(fechaVencimiento);
                    }

                } catch (DateTimeParseException e) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": el formato de fecha no es válido.");
                    continue;
                }

                comprobar.setInt(1, idProveedor);

                if (idIncidencia == null) {
                    comprobar.setNull(2, java.sql.Types.INTEGER);
                } else {
                    comprobar.setInt(2, idIncidencia);
                }

                try (ResultSet resultado = comprobar.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt("proveedor") == 0
                            || (idIncidencia != null
                            && resultado.getInt("incidencia") == 0)) {

                        System.out.println("Error en la fila " + (i + 1)
                                + ": el proveedor o la incidencia no existe.");
                        continue;
                    }
                }

                sentencia.setInt(1, idProveedor);

                if (idIncidencia == null) {
                    sentencia.setNull(2, java.sql.Types.INTEGER);
                } else {
                    sentencia.setInt(2, idIncidencia);
                }

                sentencia.setString(3, numero);
                sentencia.setString(4, fechaEmision);

                if (fechaVencimiento.isEmpty()) {
                    sentencia.setNull(5, java.sql.Types.DATE);
                } else {
                    sentencia.setString(5, fechaVencimiento);
                }

                sentencia.setDouble(6, baseImponible);
                sentencia.setDouble(7, porcentajeIva);
                sentencia.setDouble(8, importeTotal);

                sentencia.executeUpdate();

                System.out.println("Factura importada: " + numero);

                GestorLogs.registrarInfo(
                        "Factura importada correctamente: " + numero
                );
            }

            System.out.println("Importación de facturas finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar las facturas.");

            GestorLogs.registrarError(
                    "Error durante la importación de facturas.", e
            );

            e.printStackTrace();
        }
    }

    private static String obtenerFecha(Cell celda) {

        if (celda == null) {
            return "";
        }

        if (celda.getCellType() == CellType.NUMERIC
                && DateUtil.isCellDateFormatted(celda)) {

            return celda.getLocalDateTimeCellValue()
                    .toLocalDate().toString();
        }

        return new DataFormatter().formatCellValue(celda).trim();
    }

    private static String convertirFecha(String fecha) {

        try {
            return LocalDate.parse(fecha).toString();

        } catch (DateTimeParseException e) {

            return LocalDate.parse(
                    fecha,
                    DateTimeFormatter.ofPattern("d/M/uuuu")
            ).toString();
        }
    }

    public static void main(String[] args) {
        importarFacturas();
    }
}