package com.rentacar.bean;

import com.rentacar.entity.Arac;
import com.rentacar.entity.Kullanici;
import com.rentacar.entity.Rezervasyon;
import com.rentacar.facade.AracFacade;
import com.rentacar.facade.KullaniciFacade;
import com.rentacar.facade.RezervasyonFacade;
import com.rentacar.localfacade.AracFacadeLocal;
import com.rentacar.localfacade.KullaniciFacadeLocal;
import com.rentacar.localfacade.RezervasyonFacadeLocal;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import java.time.LocalDate;
import java.util.List;

@Named("rezervasyonBean")
@RequestScoped
public class RezervasyonBean {

    private RezervasyonFacadeLocal rezervasyonFacade = new RezervasyonFacade();
    private KullaniciFacadeLocal kullaniciFacade = new KullaniciFacade();
    private AracFacadeLocal aracFacade = new AracFacade();

    private Long kullaniciId;
    private Long aracId;
    private LocalDate baslangicTarihi;
    private LocalDate bitisTarihi;

    public List<Rezervasyon> getRezervasyonlar() {
        return rezervasyonFacade.rezervasyonlariListele();
    }

    public String rezervasyonOlustur() {
        Kullanici kullanici = kullaniciFacade.kullaniciBul(kullaniciId);
        Arac arac = aracFacade.aracBul(aracId);

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setKullanici(kullanici);
        rezervasyon.setArac(arac);
        rezervasyon.setBaslangicTarihi(baslangicTarihi);
        rezervasyon.setBitisTarihi(bitisTarihi);
        rezervasyon.setDurum("AKTIF");

        rezervasyonFacade.rezervasyonEkle(rezervasyon);

        return "rezervasyonlar?faces-redirect=true";
    }

    public Long getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(Long kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public Long getAracId() {
        return aracId;
    }

    public void setAracId(Long aracId) {
        this.aracId = aracId;
    }

    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }

    public void setBaslangicTarihi(LocalDate baslangicTarihi) {
        this.baslangicTarihi = baslangicTarihi;
    }

    public LocalDate getBitisTarihi() {
        return bitisTarihi;
    }

    public void setBitisTarihi(LocalDate bitisTarihi) {
        this.bitisTarihi = bitisTarihi;
    }
}
