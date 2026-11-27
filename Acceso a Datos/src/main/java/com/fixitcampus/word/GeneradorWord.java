package com.fixitcampus.word;

import com.fixitcampus.database.ConexionBD;
import com.fixitcampus.logs.GestorLogs;

import org.apache.poi.xwpf.usermodel.*;

import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GeneradorWord {

    public static void generarInforme() {

        String sql = "SELECT i.codigo, i.fecha, i.descripcion, "
                + "i.prioridad, i.estado, "
                + "u.nombre AS usuario, "
                + "e.nombre AS espacio, "
                + "c.nombre AS categoria "
                + "FROM incidencias i "
                + "JOIN usuarios u ON i.id_usuario = u.id_usuario "
                + "JOIN espacios e ON i.id_espacio = e.id_espacio "
                + "JOIN categorias c ON i.id_categoria = c.id_categoria "
                + "ORDER BY i.fecha DESC, i.codigo DESC";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery();
             XWPFDocument documento = new XWPFDocument()) {

            XWPFParagraph titulo = documento.createParagraph();
            titulo.setAlignment(ParagraphAlignment.CENTER);

            XWPFRun textoTitulo = titulo.createRun();
            textoTitulo.setText("INFORME DE INCIDENCIAS");
            textoTitulo.setBold(true);
            textoTitulo.setFontSize(18);

            XWPFParagraph introduccion = documento.createParagraph();

            XWPFRun textoIntroduccion = introduccion.createRun();
            textoIntroduccion.setText(
                    "Listado de incidencias registradas en FixIt Campus."
            );

            XWPFTable tabla = documento.createTable();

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

            XWPFTableRow cabecera = tabla.getRow(0);

            for (int i = 0; i < columnas.length; i++) {

                if (i == 0) {
                    cabecera.getCell(0).setText(columnas[i]);
                } else {
                    cabecera.addNewTableCell().setText(columnas[i]);
                }
            }

            while (resultado.next()) {

                XWPFTableRow fila = tabla.createRow();

                fila.getCell(0).setText(resultado.getString("codigo"));
                fila.getCell(1).setText(resultado.getString("fecha"));
                fila.getCell(2).setText(resultado.getString("descripcion"));
                fila.getCell(3).setText(resultado.getString("prioridad"));
                fila.getCell(4).setText(resultado.getString("estado"));
                fila.getCell(5).setText(resultado.getString("usuario"));
                fila.getCell(6).setText(resultado.getString("espacio"));
                fila.getCell(7).setText(resultado.getString("categoria"));
            }

            try (FileOutputStream archivo =
                         new FileOutputStream("informe_incidencias.docx")) {

                documento.write(archivo);
            }

            System.out.println("Documento Word generado correctamente.");

            GestorLogs.registrarInfo(
                    "Documento Word generado correctamente."
            );

        } catch (SQLException | IOException e) {

            System.out.println("Error al generar el documento Word.");

            GestorLogs.registrarError(
                    "Error al generar el documento Word.",
                    e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        generarInforme();
    }
}