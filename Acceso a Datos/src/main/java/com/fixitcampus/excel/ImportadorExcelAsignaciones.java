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

public class ImportadorExcelAsignaciones {

    public static void importarAsignaciones() {

        String ruta = "plantilla_asignaciones.xlsx";

        String consulta = "SELECT "
                + "(SELECT COUNT(*) FROM incidencias WHERE id_incidencia = ?) "
                + "AS incidencia, "
                + "(SELECT COUNT(*) FROM usuarios WHERE id_usuario = ?) "
                + "AS tecnico, "
                + "(SELECT COUNT(*) FROM usuarios WHERE id_usuario = ?) "
                + "AS administrador";

        String insertar = "INSERT INTO asignaciones "
                + "(id_incidencia, id_tecnico, id_asignado_por) "
                + "VALUES (?, ?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobar =
                     conexion.prepareStatement(consulta);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Asignaciones");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String incidencia =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String tecnico =
                        formato.formatCellValue(fila.getCell(1)).trim();
                String administrador =
                        formato.formatCellValue(fila.getCell(2)).trim();

                if (incidencia.isEmpty() || tecnico.isEmpty()
                        || administrador.isEmpty()) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": faltan campos obligatorios.");
                    continue;
                }

                int idIncidencia;
                int idTecnico;
                int idAdministrador;

                try {
                    idIncidencia = Integer.parseInt(incidencia);
                    idTecnico = Integer.parseInt(tecnico);
                    idAdministrador = Integer.parseInt(administrador);

                    if (idIncidencia <= 0 || idTecnico <= 0
                            || idAdministrador <= 0) {
                        throw new NumberFormatException();
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": los identificadores deben ser positivos.");
                    continue;
                }

                comprobar.setInt(1, idIncidencia);
                comprobar.setInt(2, idTecnico);
                comprobar.setInt(3, idAdministrador);

                try (ResultSet resultado = comprobar.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt("incidencia") == 0
                            || resultado.getInt("tecnico") == 0
                            || resultado.getInt("administrador") == 0) {
                        System.out.println("Error en la fila " + (i + 1)
                                + ": alguna referencia no existe.");
                        continue;
                    }
                }

                sentencia.setInt(1, idIncidencia);
                sentencia.setInt(2, idTecnico);
                sentencia.setInt(3, idAdministrador);
                sentencia.executeUpdate();

                System.out.println("Asignación importada correctamente.");

                GestorLogs.registrarInfo(
                        "Asignación importada para la incidencia "
                                + idIncidencia
                );
            }

            System.out.println("Importación de asignaciones finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar las asignaciones.");

            GestorLogs.registrarError(
                    "Error durante la importación de asignaciones.", e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importarAsignaciones();
    }
}