package com.rentacar.localfacade;

import com.rentacar.entity.Kullanici;

import java.util.List;

public interface KullaniciFacadeLocal {

    void kullaniciEkle(Kullanici kullanici);

    Kullanici kullaniciBul(Long id);

    List<Kullanici> kullanicilariListele();

    int musteriSayisi();

    void kullaniciGuncelle(Kullanici kullanici);

    void kullaniciSil(Long id);

    Kullanici girisYap(String email, String sifre);
}
