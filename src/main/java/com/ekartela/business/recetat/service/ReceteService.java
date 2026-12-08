package com.ekartela.business.recetat.service;

import java.util.List;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.Vendimi;
import java.time.LocalDateTime;

public interface ReceteService {

    Ilaci regjistroIlac(String emri, String substancaAktive, String forma);

    List<Ilaci> listoIlacet();

    RezultatiKontrollit kontrolloRecete(KerkesaRecete kerkesa);

    Receta regjistroVendim(Long idParalajmerimi, Vendimi vendimi, String arsyeja);

    Receta regjistroDhenie(Long idRreshti, Long idBarnatore, int sasia, LocalDateTime dataOra);

    StatistikaRecetave statistikaRecetave();

    Receta shqyrtoRecete(Long idRecete, KontekstiFarmacistit kontekstiFarmacistit);
}
