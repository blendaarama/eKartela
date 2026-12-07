package com.ekartela.business.recetat.service;

import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.Vendimi;
import java.time.LocalDateTime;

public interface ReceteService {

    RezultatiKontrollit kontrolloRecete(KerkesaRecete kerkesa);

    Receta regjistroVendim(Long idParalajmerimi, Vendimi vendimi, String arsyeja);

    Receta regjistroDhenie(Long idRreshti, Long idBarnatore, int sasia, LocalDateTime dataOra);

    Receta shqyrtoRecete(Long idRecete, KontekstiFarmacistit kontekstiFarmacistit);
}
