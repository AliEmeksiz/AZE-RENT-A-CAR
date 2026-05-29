package com.rentacar.localfacade;

import com.rentacar.entity.Arac;

import java.util.List;

public interface AracFacadeLocal {

    void aracEkle(Arac arac);

    Arac aracBul(Long id);

    List<Arac> araclariListele();

    int aracSayisi();

    List<Arac> musaitAraclariListele();

    void aracGuncelle(Arac arac);

    void aracSil(Long id);
}
