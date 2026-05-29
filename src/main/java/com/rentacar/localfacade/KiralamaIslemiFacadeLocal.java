package com.rentacar.localfacade;

import com.rentacar.entity.KiralamaIslemi;

import java.util.List;

public interface KiralamaIslemiFacadeLocal {

    void kiralamaEkle(KiralamaIslemi k);

    KiralamaIslemi kiralamaBul(Long id);

    List<KiralamaIslemi> kiralamalariListele();

    void kiralamaGuncelle(KiralamaIslemi k);

    void kiralamaSil(Long id);
}
