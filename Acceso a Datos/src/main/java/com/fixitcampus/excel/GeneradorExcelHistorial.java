package com.fixitcampus.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class GeneradorExcelHistorial {

    public static void generarPlantilla() {

        try (Workbook libro = new XSSFWorkbook()) {

            Sheet hoja = libro.createSheet("Historial Estados");

            Row cabecera = hoja.createRow(0);

            String[] columnas = {
                    "ID Incidencia",
                    "Estado Anterior",
                    "Estado Nuevo",
                    "ID Usuario"
            };

            for (int i = 0; i < columnas.length; i++) {
                cabecera.createCell(i).setCellValue(columnas[i]);
                hoja.autoSizeColumn(i);
            }

            try (FileOutputStream archivo =
                         new FileOutputStream("plantilla_historial_estados.xlsx")) {

                libro.write(archivo);
            }

            System.out.println("Plantilla de historial creada correctamente.");

        } catch (IOException e) {
            System.out.println("Error al generar la plantilla de historial.");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        generarPlantilla();
    }
}