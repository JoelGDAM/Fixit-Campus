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

public class ImportadorExcelUsuarios {

    public static void importarUsuarios() {

        String ruta = "plantilla_usuarios.xlsx";

        String consultaEmail =
                "SELECT COUNT(*) FROM usuarios WHERE email = ?";

        String consultaRol =
                "SELECT COUNT(*) FROM roles WHERE id_rol = ?";

        String insertar = "INSERT INTO usuarios "
                + "(nombre, apellidos, email, password_hash, id_rol, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (FileInputStream archivo = new FileInputStream(ruta);
             Workbook libro = WorkbookFactory.create(archivo);
             Connection conexion = ConexionBD.conectar();
             PreparedStatement comprobarEmail =
                     conexion.prepareStatement(consultaEmail);
             PreparedStatement comprobarRol =
                     conexion.prepareStatement(consultaRol);
             PreparedStatement sentencia =
                     conexion.prepareStatement(insertar)) {

            Sheet hoja = libro.getSheet("Usuarios");
            DataFormatter formato = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null) {
                    continue;
                }

                String nombre =
                        formato.formatCellValue(fila.getCell(0)).trim();
                String apellidos =
                        formato.formatCellValue(fila.getCell(1)).trim();
                String email =
                        formato.formatCellValue(fila.getCell(2)).trim();
                String passwordHash =
                        formato.formatCellValue(fila.getCell(3)).trim();
                String rol =
                        formato.formatCellValue(fila.getCell(4)).trim();
                String activo =
                        formato.formatCellValue(fila.getCell(5)).trim();

                if (nombre.isEmpty() || apellidos.isEmpty()
                        || email.isEmpty() || passwordHash.isEmpty()
                        || rol.isEmpty() || activo.isEmpty()) {

                    System.out.println("Error en la fila " + (i + 1)
                            + ": hay campos obligatorios vacíos.");
                    continue;
                }

                if (!email.contains("@") || !email.contains(".")) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": el email no tiene un formato válido.");
                    continue;
                }

                int idRol;
                int estadoActivo;

                try {
                    idRol = Integer.parseInt(rol);
                    estadoActivo = Integer.parseInt(activo);

                    if (idRol <= 0 || (estadoActivo != 0
                            && estadoActivo != 1)) {
                        throw new NumberFormatException();
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Error en la fila " + (i + 1)
                            + ": el ID de rol o el estado activo no son válidos.");
                    continue;
                }

                comprobarEmail.setString(1, email);

                try (ResultSet resultado = comprobarEmail.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt(1) > 0) {
                        System.out.println("Error en la fila " + (i + 1)
                                + ": el email ya existe.");
                        continue;
                    }
                }

                comprobarRol.setInt(1, idRol);

                try (ResultSet resultado = comprobarRol.executeQuery()) {
                    resultado.next();

                    if (resultado.getInt(1) == 0) {
                        System.out.println("Error en la fila " + (i + 1)
                                + ": el rol indicado no existe.");
                        continue;
                    }
                }

                sentencia.setString(1, nombre);
                sentencia.setString(2, apellidos);
                sentencia.setString(3, email);
                sentencia.setString(4, passwordHash);
                sentencia.setInt(5, idRol);
                sentencia.setInt(6, estadoActivo);

                sentencia.executeUpdate();

                System.out.println("Usuario insertado: " + email);

                GestorLogs.registrarInfo(
                        "Usuario importado correctamente: " + email
                );
            }

            System.out.println("Importación de usuarios finalizada.");

        } catch (IOException | SQLException e) {

            System.out.println("Error al importar los usuarios.");

            GestorLogs.registrarError(
                    "Error durante la importación de usuarios.", e
            );

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importarUsuarios();
    }
}