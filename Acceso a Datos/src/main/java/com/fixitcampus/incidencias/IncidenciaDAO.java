package com.fixitcampus.incidencias;

import com.fixitcampus.database.ConexionBD;
import com.fixitcampus.logs.GestorLogs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class IncidenciaDAO {

    public static void insertarIncidencia(
            String codigo,
            String fecha,
            String descripcion,
            String prioridad,
            String estado,
            int idUsuario,
            int idEspacio,
            int idCategoria) {

        String sql = "INSERT INTO incidencias "
                + "(codigo, fecha, descripcion, prioridad, estado, "
                + "id_usuario, id_espacio, id_categoria) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);
            sentencia.setString(2, fecha);
            sentencia.setString(3, descripcion);
            sentencia.setString(4, prioridad);
            sentencia.setString(5, estado);
            sentencia.setInt(6, idUsuario);
            sentencia.setInt(7, idEspacio);
            sentencia.setInt(8, idCategoria);

            sentencia.executeUpdate();

            System.out.println("Incidencia insertada correctamente.");

            GestorLogs.registrarInfo(
                    "Incidencia insertada correctamente: " + codigo
            );

        } catch (SQLException e) {

            System.out.println("Error al insertar la incidencia.");

            GestorLogs.registrarError(
                    "Error al insertar la incidencia " + codigo, e
            );

            e.printStackTrace();
        }
    }

    public static boolean existeCodigo(String codigo) {

        String sql = "SELECT COUNT(*) FROM incidencias WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                resultado.next();

                return resultado.getInt(1) > 0;
            }

        } catch (SQLException e) {

            GestorLogs.registrarError(
                    "Error al comprobar el código: " + codigo, e
            );

            e.printStackTrace();
            return true;
        }
    }

    public static boolean existenReferencias(
            int idUsuario,
            int idEspacio,
            int idCategoria) {

        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM usuarios WHERE id_usuario = ?) "
                + "AS usuario, "
                + "(SELECT COUNT(*) FROM espacios WHERE id_espacio = ?) "
                + "AS espacio, "
                + "(SELECT COUNT(*) FROM categorias WHERE id_categoria = ?) "
                + "AS categoria";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idUsuario);
            sentencia.setInt(2, idEspacio);
            sentencia.setInt(3, idCategoria);

            try (ResultSet resultado = sentencia.executeQuery()) {

                resultado.next();

                return resultado.getInt("usuario") > 0
                        && resultado.getInt("espacio") > 0
                        && resultado.getInt("categoria") > 0;
            }

        } catch (SQLException e) {

            GestorLogs.registrarError(
                    "Error al comprobar las referencias de la incidencia.",
                    e
            );

            e.printStackTrace();
            return false;
        }
    }
}