package com.rentacar.localfacade;

import com.rentacar.entity.Rezervasyon;

import java.util.List;

public interface RezervasyonFacadeLocal {

    void rezervasyonEkle(Rezervasyon rezervasyon);

    Rezervasyon rezervasyonBul(Long id);

    List<Rezervasyon> rezervasyonlariListele();

    void rezervasyonGuncelle(Rezervasyon rezervasyon);

    void rezervasyonSil(Long id);
}
