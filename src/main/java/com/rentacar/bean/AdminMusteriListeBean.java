package com.rentacar.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Named("adminMusteriListeBean")
@RequestScoped
public class AdminMusteriListeBean {
    private static final String URL = "jdbc:postgresql://localhost:5432/rentacar";
    private static final String USER = "postgres";
    private static final String PASSWORD = "130477";

    private List<MusteriKart> musteriler;

    public List<MusteriKart> getMusteriler() {
        if (musteriler == null) {
            musteriler = veritabanindanMusterileriListele();
        }
        return musteriler;
    }

    private List<MusteriKart> veritabanindanMusterileriListele() {
        String sql = """
                SELECT id, adsoyad, email, telefon, rol
                FROM kullanicilar
                ORDER BY id
                """;

        List<MusteriKart> liste = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                liste.add(new MusteriKart(
                        resultSet.getLong("id"),
                        resultSet.getString("adsoyad"),
                        resultSet.getString("email"),
                        resultSet.getString("telefon"),
                        resultSet.getString("rol")
                ));
            }
        } catch (SQLException e) {
            return new ArrayList<>();
        }

        return liste;
    }

    public static class MusteriKart {
        private final Long id;
        private final String adSoyad;
        private final String email;
        private final String telefon;
        private final String rol;

        public MusteriKart(Long id, String adSoyad, String email, String telefon, String rol) {
            this.id = id;
            this.adSoyad = adSoyad;
            this.email = email;
            this.telefon = telefon;
            this.rol = rol;
        }

        public Long getId() {
            return id;
        }

        public String getAdSoyad() {
            return deger(adSoyad, "İsimsiz Müşteri");
        }

        public String getEmail() {
            return deger(email, "-");
        }

        public String getTelefon() {
            return deger(telefon, "-");
        }

        public String getRol() {
            return deger(rol, "MUSTERI");
        }

        public String getBasHarfler() {
            String ad = getAdSoyad();
            if (ad.isBlank() || "İsimsiz Müşteri".equals(ad)) {
                return "--";
            }

            String[] parcalar = ad.trim().split("\\s+");
            String ilk = parcalar[0].substring(0, 1);
            String ikinci = parcalar.length > 1 ? parcalar[parcalar.length - 1].substring(0, 1) : "";
            return (ilk + ikinci).toUpperCase();
        }

        private static String deger(String value, String fallback) {
            return value == null || value.isBlank() ? fallback : value.trim();
        }
    }
}
