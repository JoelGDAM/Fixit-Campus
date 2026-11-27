package com.fixitcampus.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class GeneradorExcel {

    public static void generarPlantilla() {

        try (Workbook libro = new XSSFWorkbook()) {

            Sheet hoja = libro.createSheet("Incidencias");

            Row cabecera = hoja.createRow(0);

            String[] columnas = {
                    "Código",
                    "Fecha",
                    "Descripción",
                    "Prioridad",
                    "Estado",
                    "Usuario",
                    "Espacio",
                    "Categoría"
            };

            for (int i = 0; i < columnas.length; i++) {
                Cell celda = cabecera.createCell(i);
                celda.setCellValue(columnas[i]);
                hoja.autoSizeColumn(i);
            }

            try (FileOutputStream archivo =
                         new FileOutputStream("plantilla_incidencias.xlsx")) {

                libro.write(archivo);
            }

            System.out.println("Plantilla Excel creada correctamente.");

        } catch (IOException e) {
            System.out.println("Error al generar la plantilla Excel.");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        generarPlantilla();
    }

}