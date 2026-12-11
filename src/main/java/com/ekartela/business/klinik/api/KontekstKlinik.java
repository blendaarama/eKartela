package com.ekartela.business.klinik.api;

import com.ekartela.business.klinik.model.GjendjaVizites;
import java.util.List;

public record KontekstKlinik(Long idPacienti, Long idVizite, GjendjaVizites gjendjaVizites,
                             List<String> diagnozat, List<AlergjiaPamje> alergjite) {

    public record AlergjiaPamje(Long id, String substanca, String ashpersia, String reaksioni) { }
}
