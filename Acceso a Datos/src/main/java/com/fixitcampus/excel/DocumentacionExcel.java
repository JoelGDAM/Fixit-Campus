package com.fixitcampus.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class DocumentacionExcel {

    public static void generarDocumentacion() {

        try (Workbook libro = new XSSFWorkbook()) {

            String[] cabeceras = {
                    "Campo",
                    "Tipo de dato",
                    "Obligatorio",
                    "Relación",
                    "Descripción"
            };

            // Documentación de las 11 plantillas.
            crearHoja(libro, "Roles", cabeceras, new String[][]{
                    {"Nombre", "VARCHAR(30)", "Sí",
                            "Único en roles", "Nombre del rol."},
                    {"Descripción", "VARCHAR(150)", "No",
                            "Ninguna", "Descripción del rol."}
            });

            crearHoja(libro, "Usuarios", cabeceras, new String[][]{
                    {"Nombre", "VARCHAR(50)", "Sí",
                            "Ninguna", "Nombre del usuario."},
                    {"Apellidos", "VARCHAR(80)", "Sí",
                            "Ninguna", "Apellidos del usuario."},
                    {"Email", "VARCHAR(100)", "Sí",
                            "Único en usuarios", "Correo electrónico del usuario."},
                    {"Password Hash", "VARCHAR(255)", "Sí",
                            "Ninguna", "Contraseña almacenada mediante un hash."},
                    {"ID Rol", "INT", "Sí",
                            "roles.id_rol", "Rol asignado al usuario."},
                    {"Activo", "TINYINT(1)", "Sí",
                            "Ninguna", "Indica si el usuario está activo (0 o 1)."}
            });

            crearHoja(libro, "Espacios", cabeceras, new String[][]{
                    {"Nombre", "VARCHAR", "Sí",
                            "Ninguna", "Nombre del espacio."},
                    {"Tipo", "VARCHAR", "Sí",
                            "Ninguna", "Tipo de espacio."},
                    {"Planta", "VARCHAR", "Sí",
                            "Ninguna", "Planta en la que se encuentra."},
                    {"Descripción", "VARCHAR", "No",
                            "Ninguna", "Descripción del espacio."}
            });

            crearHoja(libro, "Categorías", cabeceras, new String[][]{
                    {"Nombre", "VARCHAR(50)", "Sí",
                            "Único en categorias", "Nombre de la categoría."},
                    {"Descripción", "VARCHAR(150)", "No",
                            "Ninguna", "Descripción de la categoría."}
            });

            crearHoja(libro, "Incidencias", cabeceras, new String[][]{
                    {"Código", "VARCHAR(10)", "Sí",
                            "Único en incidencias", "Identificador de la incidencia."},
                    {"Fecha", "DATE", "Sí",
                            "Ninguna", "Fecha de registro de la incidencia."},
                    {"Descripción", "TEXT", "Sí",
                            "Ninguna", "Descripción de la avería."},
                    {"Prioridad", "VARCHAR(10)", "Sí",
                            "Ninguna", "Alta, Media o Baja."},
                    {"Estado", "VARCHAR(15)", "Sí",
                            "Ninguna", "ABIERTA, EN CURSO o RESUELTA."},
                    {"ID Usuario", "INT", "Sí",
                            "usuarios.id_usuario", "Usuario que registra la incidencia."},
                    {"ID Espacio", "INT", "Sí",
                            "espacios.id_espacio", "Espacio donde ocurre la avería."},
                    {"ID Categoría", "INT", "Sí",
                            "categorias.id_categoria", "Categoría de la incidencia."}
            });

            crearHoja(libro, "Comentarios", cabeceras, new String[][]{
                    {"ID Incidencia", "INT", "Sí",
                            "incidencias.id_incidencia", "Incidencia a la que pertenece el comentario."},
                    {"ID Usuario", "INT", "Sí",
                            "usuarios.id_usuario", "Usuario que escribe el comentario."},
                    {"Contenido", "TEXT", "Sí",
                            "Ninguna", "Texto del comentario."}
            });

            crearHoja(libro, "Historial estados", cabeceras, new String[][]{
                    {"ID Incidencia", "INT", "Sí",
                            "incidencias.id_incidencia", "Incidencia cuyo estado cambia."},
                    {"Estado Anterior", "VARCHAR(15)", "No",
                            "Ninguna", "Estado que tenía anteriormente."},
                    {"Estado Nuevo", "VARCHAR(15)", "Sí",
                            "Ninguna", "Nuevo estado de la incidencia."},
                    {"ID Usuario", "INT", "Sí",
                            "usuarios.id_usuario", "Usuario que realiza el cambio."}
            });

            crearHoja(libro, "Asignaciones", cabeceras, new String[][]{
                    {"ID Incidencia", "INT", "Sí",
                            "incidencias.id_incidencia", "Incidencia asignada."},
                    {"ID Técnico", "INT", "Sí",
                            "usuarios.id_usuario", "Técnico que recibe la asignación."},
                    {"ID Asignado Por", "INT", "Sí",
                            "usuarios.id_usuario", "Usuario que realiza la asignación."}
            });

            crearHoja(libro, "Fotos", cabeceras, new String[][]{
                    {"ID Incidencia", "INT", "Sí",
                            "incidencias.id_incidencia", "Incidencia relacionada con la foto."},
                    {"ID Usuario", "INT", "Sí",
                            "usuarios.id_usuario", "Usuario que sube la foto."},
                    {"Nombre Archivo", "VARCHAR(150)", "Sí",
                            "Ninguna", "Nombre del archivo de imagen."},
                    {"Ruta Archivo", "VARCHAR(255)", "Sí",
                            "Ninguna", "Ubicación del archivo."}
            });

            crearHoja(libro, "Proveedores", cabeceras, new String[][]{
                    {"Nombre", "VARCHAR(100)", "Sí",
                            "Ninguna", "Nombre del proveedor."},
                    {"CIF", "VARCHAR(15)", "Sí",
                            "Único en proveedores", "Identificador fiscal del proveedor."},
                    {"Email", "VARCHAR(100)", "No",
                            "Ninguna", "Correo electrónico del proveedor."},
                    {"Teléfono", "VARCHAR(20)", "No",
                            "Ninguna", "Teléfono de contacto."},
                    {"Dirección", "VARCHAR(150)", "No",
                            "Ninguna", "Dirección del proveedor."},
                    {"Tipo Servicio", "VARCHAR(60)", "No",
                            "Ninguna", "Servicio que ofrece el proveedor."},
                    {"Activo", "TINYINT(1)", "Sí",
                            "Ninguna", "Indica si el proveedor está activo (0 o 1)."}
            });

            crearHoja(libro, "Facturas", cabeceras, new String[][]{
                    {"ID Proveedor", "INT", "Sí",
                            "proveedores.id_proveedor", "Proveedor que emite la factura."},
                    {"ID Incidencia", "INT", "No",
                            "incidencias.id_incidencia", "Incidencia relacionada, si existe."},
                    {"Número Factura", "VARCHAR(30)", "Sí",
                            "Ninguna", "Número identificativo de la factura."},
                    {"Fecha Emisión", "DATE", "Sí",
                            "Ninguna", "Fecha de emisión de la factura."},
                    {"Fecha Vencimiento", "DATE", "No",
                            "Ninguna", "Fecha límite de pago."},
                    {"Base Imponible", "DECIMAL(10,2)", "Sí",
                            "Ninguna", "Importe antes de aplicar el IVA."},
                    {"IVA", "DECIMAL(5,2)", "Sí",
                            "Ninguna", "Porcentaje de IVA aplicado."},
                    {"Total", "DECIMAL(10,2)", "Sí",
                            "Ninguna", "Importe total de la factura."}
            });

            try (FileOutputStream archivo =
                         new FileOutputStream("documentacion_excel.xlsx")) {

                libro.write(archivo);
            }

            System.out.println(
                    "Documentación Excel creada correctamente."
            );

        } catch (IOException e) {

            System.out.println(
                    "Error al generar la documentación Excel."
            );
            e.printStackTrace();
        }
    }

    private static void crearHoja(
            Workbook libro,
            String nombreHoja,
            String[] cabeceras,
            String[][] datos) {

        Sheet hoja = libro.createSheet(nombreHoja);

        Row cabecera = hoja.createRow(0);

        for (int i = 0; i < cabeceras.length; i++) {
            cabecera.createCell(i).setCellValue(cabeceras[i]);
        }

        for (int i = 0; i < datos.length; i++) {

            Row fila = hoja.createRow(i + 1);

            for (int j = 0; j < datos[i].length; j++) {
                fila.createCell(j).setCellValue(datos[i][j]);
            }
        }

        for (int i = 0; i < cabeceras.length; i++) {
            hoja.autoSizeColumn(i);
        }
    }

    public static void main(String[] args) {
        generarDocumentacion();
    }
}