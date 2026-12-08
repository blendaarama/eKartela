package com.ekartela.presentation.klinik;

import com.ekartela.business.klinik.service.KerkesaTeDhenash;

import java.time.LocalDate;

public record TeDhenatDto(String lloji,
                          String substanca, String ashpersia, String reaksioni, String statusi,
                          String llojiVaksines, LocalDate data, String doza, String numriISerise) {

    // kontrollori e kthen DTO-ne ne kerkese te shtreses se biznesit
    public KerkesaTeDhenash neKerkese() {
        return new KerkesaTeDhenash(lloji, substanca, ashpersia, reaksioni, statusi, llojiVaksines, data, doza, numriISerise);
    }
}
