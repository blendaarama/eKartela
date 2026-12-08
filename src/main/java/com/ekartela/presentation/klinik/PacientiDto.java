package com.ekartela.presentation.klinik;

import com.ekartela.business.klinik.service.KerkesaPacienti;

import java.time.LocalDate;

public record PacientiDto(String numriPersonal, String emri, String mbiemri,
                          LocalDate dataLindjes, String gjinia, String telefoni) {

    // kontrollori e kthen DTO-ne ne kerkese te shtreses se biznesit
    public KerkesaPacienti neKerkese() {
        return new KerkesaPacienti(numriPersonal, emri, mbiemri, dataLindjes, gjinia, telefoni);
    }
}
