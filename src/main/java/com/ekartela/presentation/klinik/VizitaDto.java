package com.ekartela.presentation.klinik;

import com.ekartela.business.klinik.service.KerkesaVizite;

public record VizitaDto(Long idPacienti, Long idMjeku, Long idInstitucioni,
                        String arsyeja, String shenimiKlinik) {

    // kontrollori e kthen DTO-ne ne kerkese te shtreses se biznesit
    public KerkesaVizite neKerkese() {
        return new KerkesaVizite(idPacienti, idMjeku, idInstitucioni, arsyeja, shenimiKlinik);
    }
}
