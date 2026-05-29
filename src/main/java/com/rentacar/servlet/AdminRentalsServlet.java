package com.rentacar.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;

@WebServlet("/adminRentals")
public class AdminRentalsServlet extends HttpServlet {
    private static final String URL = "jdbc:postgresql://localhost:5432/rentacar";
    private static final String USER = "postgres";
    private static final String PASSWORD = "130477";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String sql = """
                SELECT
                    ki.id,
                    ki.baslangic_tarihi,
                    ki.bitis_tarihi,
                    ki.durum,
                    k.adsoyad,
                    k.email,
                    k.telefon,
                    a.marka,
                    a.model,
                    a.plaka,
                    a.gunluk_ucret
                FROM kiralama_islemleri ki
                JOIN kullanicilar k ON k.id = ki.kullanici_id
                JOIN araclar a ON a.id = ki.arac_id
                ORDER BY ki.id DESC
                """;
        String syncStatusSql = """
                UPDATE araclar
                SET arac_durumu = 'KIRADA'
                WHERE id IN (
                    SELECT arac_id
                    FROM kiralama_islemleri
                    WHERE durum = 'AKTIF'
                )
                """;

        StringBuilder json = new StringBuilder("[");

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement syncStatement = connection.prepareStatement(syncStatusSql);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            syncStatement.executeUpdate();

            try (ResultSet resultSet = statement.executeQuery()) {
                boolean first = true;
                while (resultSet.next()) {
                    if (!first) {
                        json.append(',');
                    }
                    first = false;

                    Date startDate = resultSet.getDate("baslangic_tarihi");
                    Date endDate = resultSet.getDate("bitis_tarihi");
                    BigDecimal dailyPrice = resultSet.getBigDecimal("gunluk_ucret");
                    long days = 0;

                    if (startDate != null && endDate != null && endDate.toLocalDate().isAfter(startDate.toLocalDate())) {
                        days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
                    }

                    BigDecimal total = dailyPrice == null ? BigDecimal.ZERO : dailyPrice.multiply(BigDecimal.valueOf(days));

                    json.append('{')
                            .append("\"id\":").append(resultSet.getLong("id")).append(',')
                            .append("\"customerName\":\"").append(escapeJson(resultSet.getString("adsoyad"))).append("\",")
                            .append("\"email\":\"").append(escapeJson(resultSet.getString("email"))).append("\",")
                            .append("\"phone\":\"").append(escapeJson(resultSet.getString("telefon"))).append("\",")
                            .append("\"carName\":\"").append(escapeJson(resultSet.getString("marka") + " " + resultSet.getString("model"))).append("\",")
                            .append("\"plate\":\"").append(escapeJson(resultSet.getString("plaka"))).append("\",")
                            .append("\"startDate\":\"").append(escapeJson(startDate == null ? "" : startDate.toString())).append("\",")
                            .append("\"endDate\":\"").append(escapeJson(endDate == null ? "" : endDate.toString())).append("\",")
                            .append("\"total\":\"").append(escapeJson(total.toPlainString())).append("\",")
                            .append("\"status\":\"").append(escapeJson(resultSet.getString("durum"))).append("\"")
                            .append('}');
                }
            }
        } catch (SQLException e) {
            json.setLength(0);
            json.append("[]");
        }

        json.append(']');
        response.getWriter().write(json.toString());
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
