package com.fixitcampus.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class GeneradorExcelFacturas {

    public static void generarPlantilla() {

        try (Workbook libro = new XSSFWorkbook()) {

            Sheet hoja = libro.createSheet("Facturas");

            Row cabecera = hoja.createRow(0);

            String[] columnas = {
                    "ID Proveedor",
                    "ID Incidencia",
                    "Número Factura",
                    "Fecha Emisión",
                    "Fecha Vencimiento",
                    "Base Imponible",
                    "IVA",
                    "Total"
            };

            for (int i = 0; i < columnas.length; i++) {
                cabecera.createCell(i).setCellValue(columnas[i]);
                hoja.autoSizeColumn(i);
            }

            try (FileOutputStream archivo =
                         new FileOutputStream("plantilla_facturas.xlsx")) {

                libro.write(archivo);
            }

            System.out.println("Plantilla de facturas creada correctamente.");

        } catch (IOException e) {
            System.out.println("Error al generar la plantilla de facturas.");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        generarPlantilla();
    }
}