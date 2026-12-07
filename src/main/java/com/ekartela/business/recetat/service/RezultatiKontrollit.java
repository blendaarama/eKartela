package com.ekartela.business.recetat.service;

import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import java.util.List;

public record RezultatiKontrollit(Receta receta, List<ParalajmerimiRecetes> paralajmerimet) {

    public boolean kaRrezik() {
        return !paralajmerimet.isEmpty();
    }
}
