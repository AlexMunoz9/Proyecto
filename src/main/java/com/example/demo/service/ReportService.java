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

    public void exportar(IExportar expo, File destino, String formato, String reporte) throws SQLException, JRException, IOException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/qualitytrack");
        String usuario = System.getenv().getOrDefault("DB_USER", "postgres");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "bdserver1234");

        try(InputStream plantilla = getClass().getResourceAsStream("/reports/U.jrxml");
            Connection connection = DriverManager.getConnection(url, usuario, password))
        {
            JasperReport jasperReport = JasperCompileManager.compileReport(plantilla);
            Map<String, Object> parameters = new HashMap<>();

            if(formato.equalsIgnoreCase(Formato.XLSX.name())){
                parameters.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.TRUE);
            }

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, connection);

            expo.exportar(jasperPrint,  destino);
        }
    }
}
