package com.ekartela.business.klinik.service;

import java.util.List;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.api.KontekstiKerkuesit;
import com.ekartela.business.klinik.model.Vizita;

public interface KartelaService {

    Pacienti regjistroPacient(KerkesaPacienti kerkesa);

    List<Pacienti> listoPacientet();

    Vizita regjistroVizite(KerkesaVizite kerkesa);

    Vizita regjistroDiagnoze(Long idVizite, KerkesaDiagnoze kerkesa);

    void regjistroAlergjiOseVaksine(Long idPacienti, KerkesaTeDhenash teDhenat);

    Vizita mbyllVizite(Long idVizite, Long idMjeku);

    Vizita shtoKorrigjim(Long idVizite, Long idMjeku, String arsyeja, String tekstiIRi);

    Historiku merrHistorikun(Long idPacienti, KontekstiKerkuesit kontekstiKerkuesit);

    Historiku merrKartelenEPacientit(Long idPacienti);

    StatistikaKlinike statistikaKlinike();
}
