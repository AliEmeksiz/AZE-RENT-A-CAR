package com.rentacar.localfacade;

import com.rentacar.entity.Odeme;

import java.util.List;

public interface OdemeFacadeLocal {

    void odemeEkle(Odeme odeme);

    Odeme odemeBul(Long id);

    List<Odeme> odemeleriListele();

    void odemeGuncelle(Odeme odeme);

    void odemeSil(Long id);
}
