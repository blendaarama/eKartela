package com.ekartela.presentation.klinik;

import com.ekartela.business.klinik.service.KerkesaDiagnoze;

public record DiagnozaDto(String kodiICD10, String pershkrimi, String statusi) {

    // kontrollori e kthen DTO-ne ne kerkese te shtreses se biznesit
    public KerkesaDiagnoze neKerkese() {
        return new KerkesaDiagnoze(kodiICD10, pershkrimi, statusi);
    }
}
