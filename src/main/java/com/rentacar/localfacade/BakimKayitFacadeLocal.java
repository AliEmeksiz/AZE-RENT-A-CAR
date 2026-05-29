package com.rentacar.localfacade;

import com.rentacar.entity.BakimKayit;

import java.util.List;

public interface BakimKayitFacadeLocal {

    void bakimEkle(BakimKayit b);

    BakimKayit bakimBul(Long id);

    List<BakimKayit> bakimlariListele();

    void bakimGuncelle(BakimKayit b);

    void bakimSil(Long id);
}
