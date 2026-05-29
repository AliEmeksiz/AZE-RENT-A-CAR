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

@WebServlet("/adminUsers")
public class AdminUsersServlet extends HttpServlet {
    private static final String URL = "jdbc:postgresql://localhost:5432/rentacar";
    private static final String USER = "postgres";
    private static final String PASSWORD = "130477";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String sql = """
                SELECT id, adsoyad, email, telefon, rol
                FROM kullanicilar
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
                        .append("\"adSoyad\":\"").append(escapeJson(resultSet.getString("adsoyad"))).append("\",")
                        .append("\"email\":\"").append(escapeJson(resultSet.getString("email"))).append("\",")
                        .append("\"telefon\":\"").append(escapeJson(resultSet.getString("telefon"))).append("\",")
                        .append("\"rol\":\"").append(escapeJson(resultSet.getString("rol"))).append("\"")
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
