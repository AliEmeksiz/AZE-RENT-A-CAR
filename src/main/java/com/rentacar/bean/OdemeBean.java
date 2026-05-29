package com.rentacar.bean;

import com.rentacar.entity.Odeme;
import com.rentacar.facade.OdemeFacade;
import com.rentacar.localfacade.OdemeFacadeLocal;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import java.util.List;

@Named("odemeBean")
@RequestScoped
public class OdemeBean {

    private OdemeFacadeLocal odemeFacade = new OdemeFacade();

    public List<Odeme> getOdemeler() {
        return odemeFacade.odemeleriListele();
    }
}
