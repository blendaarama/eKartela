package com.ekartela.business.recetat.service;

import java.util.List;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.Vendimi;
import java.time.LocalDateTime;

public interface ReceteService {

    Ilaci regjistroIlac(String emri, String substancaAktive, String kodiATC, String forma, String fuqia);

    List<Ilaci> listoIlacet();

    RezultatiKontrollit kontrolloRecete(KerkesaRecete kerkesa);

    Receta regjistroVendim(Long idParalajmerimi, Vendimi vendimi, String arsyeja);

    RezultatiKontrollit ndryshoRecete(Long idParalajmerimi, List<KerkesaRecete.Rresht> rreshtatERinj);

    Receta regjistroDhenie(Long idRreshti, Long idBarnatore, int sasia, LocalDateTime dataOra, String zevendesim);

    Receta shqyrtoRecete(Long idRecete, KontekstiFarmacistit kontekstiFarmacistit);
}
