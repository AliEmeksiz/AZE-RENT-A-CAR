package com.rentacar.bean;

import com.rentacar.entity.KiralamaIslemi;
import com.rentacar.facade.KiralamaIslemiFacade;
import com.rentacar.localfacade.KiralamaIslemiFacadeLocal;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import java.util.List;

@Named("kiralamaIslemiBean")
@RequestScoped
public class KiralamaIslemiBean {

    private KiralamaIslemiFacadeLocal kiralamaFacade = new KiralamaIslemiFacade();

    public List<KiralamaIslemi> getKiralamalar() {
        return kiralamaFacade.kiralamalariListele();
    }
}
