package com.fixitcampus.excel;

import com.fixitcampus.incidencias.IncidenciaDAO;
import com.fixitcampus.logs.GestorLogs;

import org.apache.poi.ss.usermodel.*;

import java.io.FileInputStream;
import java.io.IOException;

public class ImportadorExcel {

    public static void leerExcel() {

        String ruta = "plantilla_incidencias.xlsx";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo)) {

            Sheet hoja = libro.getSheet("Incidencias");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String codigo = formato.formatCellValue(fila.getCell(0));

                if (codigo.isEmpty()) {
                    continue;
                }

                Cell celdaFecha = fila.getCell(1);
                String fecha;

                if (celdaFecha != null
                        && celdaFecha.getCellType() == CellType.NUMERIC
                        && DateUtil.isCellDateFormatted(celdaFecha)) {

                    fecha = celdaFecha.getLocalDateTimeCellValue()
                            .toLocalDate().toString();

                } else {
                    fecha = formato.formatCellValue(celdaFecha);
                }

                String descripcion = formato.formatCellValue(fila.getCell(2));
                String prioridad = formato.formatCellValue(fila.getCell(3));
                String estado = formato.formatCellValue(fila.getCell(4));
                String usuario = formato.formatCellValue(fila.getCell(5));
                String espacio = formato.formatCellValue(fila.getCell(6));
                String categoria = formato.formatCellValue(fila.getCell(7));

                String error = ValidadorExcel.validarIncidencia(
                        codigo, fecha, descripcion, prioridad, estado,
                        usuario, espacio, categoria
                );

                if (!error.isEmpty()) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": " + error);

                    GestorLogs.registrarError(
                            "Error al importar la fila " + (i + 1)
                                    + ": " + error,
                            new Exception(error)
                    );

                    continue;
                }

                if (IncidenciaDAO.existeCodigo(codigo)) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": el código " + codigo + " ya existe.");

                    GestorLogs.registrarError(
                            "Código duplicado en la fila " + (i + 1)
                                    + ": " + codigo,
                            new Exception("El código ya existe.")
                    );

                    continue;
                }

                if (!IncidenciaDAO.existenReferencias(
                        Integer.parseInt(usuario),
                        Integer.parseInt(espacio),
                        Integer.parseInt(categoria))) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": el usuario, espacio o categoría no existe.");

                    GestorLogs.registrarError(
                            "Referencia inexistente en la fila " + (i + 1),
                            new Exception("El usuario, espacio o categoría no existe.")
                    );

                    continue;
                }

                IncidenciaDAO.insertarIncidencia(
                        codigo, fecha, descripcion, prioridad, estado,
                        Integer.parseInt(usuario),
                        Integer.parseInt(espacio),
                        Integer.parseInt(categoria)
                );

                GestorLogs.registrarInfo(
                        "Incidencia importada correctamente: " + codigo
                );
            }

            System.out.println("Importación finalizada.");
            GestorLogs.registrarInfo("Importación de Excel finalizada.");

        } catch (IOException e) {

            System.out.println("Error al leer el archivo Excel.");

            GestorLogs.registrarError(
                    "Error al leer el archivo Excel.",
                    e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        leerExcel();
    }
}