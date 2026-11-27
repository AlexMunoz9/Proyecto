package com.example.demo.service;

import com.example.demo.config.IExportar;
import net.sf.jasperreports.engine.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ReportService {

    public enum Formato {
        PDF, XLSX
    }

    public void exportar(IExportar expo, File destino,
                         String formato, String reporte,
                         Long usuarioId)
            throws SQLException, JRException, IOException {

        // Validar usuario
        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "No se ha identificado al estudiante"
            );
        }

        // Configuración de PostgreSQL
        String url = System.getenv().getOrDefault(
                "DB_URL",
                "jdbc:postgresql://localhost:5432/qualitytrack"
        );

        String usuario = System.getenv().getOrDefault(
                "DB_USER", "postgres"
        );

        String password = System.getenv("DB_PASSWORD");

        if (password == null) {
            throw new IOException(
                    "Configura la variable DB_PASSWORD"
            );
        }

        // Cargar plantilla
        try (InputStream plantilla = getClass()
                .getResourceAsStream("/reports/" + reporte + ".jrxml")) {

            if (plantilla == null) {
                throw new IOException(
                        "No se encontró la plantilla: "
                                + reporte + ".jrxml"
                );
            }

            // Conexión a PostgreSQL
            try (Connection connection = DriverManager.getConnection(
                    url, usuario, password)) {

                // Compilar reporte
                JasperReport jasperReport =
                        JasperCompileManager.compileReport(plantilla);

                // Parámetros del reporte
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("USUARIO_ID", usuarioId);

                // Configuración para Excel
                if (formato.equalsIgnoreCase(Formato.XLSX.name())) {
                    parameters.put(
                            JRParameter.IS_IGNORE_PAGINATION,
                            Boolean.TRUE
                    );
                }

                // Generar reporte
                JasperPrint jasperPrint =
                        JasperFillManager.fillReport(
                                jasperReport,
                                parameters,
                                connection
                        );

                // Diagnóstico
                System.out.println("Reporte: " + reporte);
                System.out.println("Estudiante ID: " + usuarioId);
                System.out.println("Base de datos: " + connection.getCatalog());
                System.out.println("Formato: " + formato);
                System.out.println("Paginas generadas: "
                        + jasperPrint.getPages().size());

                // Exportar archivo
                expo.exportar(jasperPrint, destino);

                System.out.println("Exportacion finalizada");
            }
        }
    }
}