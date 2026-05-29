package com.rentacar.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/adminVehicles")
public class AdminVehiclesServlet extends HttpServlet {
    private static final String URL = "jdbc:postgresql://localhost:5432/rentacar";
    private static final String USER = "postgres";
    private static final String PASSWORD = "130477";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String sql = """
                SELECT id, marka, model, yil, plaka, gunluk_ucret, arac_durumu
                FROM araclar
                ORDER BY id
                """;

        StringBuilder json = new StringBuilder("[");

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            boolean first = true;
            while (resultSet.next()) {
                if (!first) {
                    json.append(',');
                }
                first = false;

                json.append('{')
                        .append("\"id\":").append(resultSet.getLong("id")).append(',')
                        .append("\"marka\":\"").append(escapeJson(resultSet.getString("marka"))).append("\",")
                        .append("\"model\":\"").append(escapeJson(resultSet.getString("model"))).append("\",")
                        .append("\"yil\":").append(resultSet.getInt("yil")).append(',')
                        .append("\"plaka\":\"").append(escapeJson(resultSet.getString("plaka"))).append("\",")
                        .append("\"gunlukUcret\":\"").append(escapeJson(String.valueOf(resultSet.getBigDecimal("gunluk_ucret")))).append("\",")
                        .append("\"durum\":\"").append(escapeJson(resultSet.getString("arac_durumu"))).append("\"")
                        .append('}');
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
