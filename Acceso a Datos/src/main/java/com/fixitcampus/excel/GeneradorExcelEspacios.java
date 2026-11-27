package com.fixitcampus.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class GeneradorExcelEspacios {

    public static void generarPlantilla() {

        try (Workbook libro = new XSSFWorkbook()) {

            Sheet hoja = libro.createSheet("Espacios");

            Row cabecera = hoja.createRow(0);

            String[] columnas = {
                    "Nombre",
                    "Tipo",
                    "Planta",
                    "Descripción"
            };

            for (int i = 0; i < columnas.length; i++) {
                cabecera.createCell(i).setCellValue(columnas[i]);
                hoja.autoSizeColumn(i);
            }

            try (FileOutputStream archivo =
                         new FileOutputStream("plantilla_espacios.xlsx")) {

                libro.write(archivo);
            }

            System.out.println("Plantilla de espacios creada correctamente.");

        } catch (IOException e) {
            System.out.println("Error al generar la plantilla de espacios.");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        generarPlantilla();
    }
}