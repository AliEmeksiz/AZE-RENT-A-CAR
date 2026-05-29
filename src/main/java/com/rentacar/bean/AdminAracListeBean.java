package com.rentacar.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Named("adminAracListeBean")
@RequestScoped
public class AdminAracListeBean {
    private static final String URL = "jdbc:postgresql://localhost:5432/rentacar";
    private static final String USER = "postgres";
    private static final String PASSWORD = "130477";

    private List<AracKart> araclar;

    public List<AracKart> getAraclar() {
        if (araclar == null) {
            araclar = veritabanindanAraclariListele();
            if (araclar.isEmpty()) {
                araclar = varsayilanAraclar();
            }
        }
        return araclar;
    }

    private List<AracKart> veritabanindanAraclariListele() {
        String sql = """
                SELECT id, marka, model, yil, plaka, gunluk_ucret, arac_durumu
                FROM araclar
                ORDER BY id
                """;

        List<AracKart> liste = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                liste.add(new AracKart(
                        resultSet.getLong("id"),
                        resultSet.getString("marka"),
                        resultSet.getString("model"),
                        resultSet.getInt("yil"),
                        resultSet.getString("plaka"),
                        resultSet.getBigDecimal("gunluk_ucret"),
                        resultSet.getString("arac_durumu")
                ));
            }
        } catch (SQLException e) {
            return new ArrayList<>();
        }

        return liste;
    }

    private List<AracKart> varsayilanAraclar() {
        List<AracKart> liste = new ArrayList<>();
        liste.add(new AracKart(1L, "BMW", "3 Series", 2024, "34 BMW 330", new BigDecimal("120.00"), "KIRADA"));
        liste.add(new AracKart(2L, "Audi", "A4", 2023, "06 AUD 404", new BigDecimal("70.00"), "MUSAIT"));
        liste.add(new AracKart(3L, "Toyota", "Corolla", 2022, "34 TYC 202", new BigDecimal("45.00"), "MUSAIT"));
        liste.add(new AracKart(4L, "Mercedes", "EQA", 2024, "34 EQA 700", new BigDecimal("95.00"), "KIRADA"));
        liste.add(new AracKart(10L, "Volkswagen", "Golf", 2023, "34 AZE 104", new BigDecimal("50.00"), "KIRADA"));
        liste.add(new AracKart(25L, "Renault", "Clio", 2022, "34 RNO 060", new BigDecimal("60.00"), "MUSAIT"));
        liste.add(new AracKart(44L, "BMW", "3 Series", 2024, "44 BMW 330", new BigDecimal("120.00"), "MUSAIT"));
        return liste;
    }

    public static class AracKart {
        private final Long id;
        private final String marka;
        private final String model;
        private final int yil;
        private final String plaka;
        private final BigDecimal gunlukUcret;
        private final String durum;

        public AracKart(Long id, String marka, String model, int yil, String plaka, BigDecimal gunlukUcret, String durum) {
            this.id = id;
            this.marka = marka;
            this.model = model;
            this.yil = yil;
            this.plaka = plaka;
            this.gunlukUcret = gunlukUcret == null ? BigDecimal.ZERO : gunlukUcret;
            this.durum = durum;
        }

        public Long getId() {
            return id;
        }

        public String getMarka() {
            return marka;
        }

        public String getModel() {
            return model;
        }

        public int getYil() {
            return yil;
        }

        public String getPlaka() {
            return plaka;
        }

        public BigDecimal getGunlukUcret() {
            return gunlukUcret;
        }

        public String getAd() {
            return (deger(marka) + " " + deger(model)).trim();
        }

        public String getKonum() {
            String plakaDegeri = deger(plaka);
            if (plakaDegeri.startsWith("06")) {
                return "Ankara";
            }
            if (plakaDegeri.startsWith("44")) {
                return "Malatya";
            }
            return "İstanbul";
        }

        public String getTip() {
            String ad = getAd().toLowerCase();
            if (ad.contains("golf") || ad.contains("clio")) {
                return "Hatchback";
            }
            if (ad.contains("eqa") || ad.contains("mercedes")) {
                return "SUV";
            }
            return "Sedan";
        }

        public String getDurumEtiketi() {
            return switch (deger(durum)) {
                case "KIRADA" -> "Kirada";
                case "BAKIMDA" -> "Bakımda";
                case "REZERVE" -> "Rezerve";
                default -> "Müsait";
            };
        }

        public String getDurumCssSinifi() {
            return switch (deger(durum)) {
                case "KIRADA", "REZERVE" -> "rented";
                case "BAKIMDA" -> "maintenance";
                default -> "available";
            };
        }

        public String getResim() {
            String ad = getAd().toLowerCase();
            if (ad.contains("toyota")) {
                return "image/toyota-2.png";
            }
            if (ad.contains("audi")) {
                return "image/audi-a4.png";
            }
            if (ad.contains("bmw")) {
                return "image/bmw-3-series.png";
            }
            if (ad.contains("mercedes") || ad.contains("eqa")) {
                return "image/car.png";
            }
            if (ad.contains("volkswagen") || ad.contains("golf")) {
                return "image/wolkswagen-golf.png";
            }
            if (ad.contains("renault") || ad.contains("clio")) {
                return "image/renault-clio.png";
            }
            return "image/car.png";
        }

        private static String deger(String value) {
            return value == null ? "" : value.trim();
        }
    }
}
