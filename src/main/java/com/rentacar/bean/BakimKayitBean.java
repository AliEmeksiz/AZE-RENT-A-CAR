package com.rentacar.bean;

import com.rentacar.entity.BakimKayit;
import com.rentacar.facade.BakimKayitFacade;
import com.rentacar.localfacade.BakimKayitFacadeLocal;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import java.util.List;

@Named("bakimKayitBean")
@RequestScoped
public class BakimKayitBean {

    private BakimKayitFacadeLocal bakimFacade = new BakimKayitFacade();

    public List<BakimKayit> getBakimKayitlari() {
        return bakimFacade.bakimlariListele();
    }
}
