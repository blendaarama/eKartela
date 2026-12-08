package com.ekartela.business.klinik.service;

import java.util.List;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.presentation.klinik.PacientiDto;
import com.ekartela.business.klinik.api.KontekstiKerkuesit;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.presentation.klinik.DiagnozaDto;
import com.ekartela.presentation.klinik.TeDhenatDto;
import com.ekartela.presentation.klinik.VizitaDto;

public interface KartelaService {

    Pacienti regjistroPacient(PacientiDto pacientiDto);

    List<Pacienti> listoPacientet();

    Vizita regjistroVizite(VizitaDto vizitaDto);

    Vizita regjistroDiagnoze(Long idVizite, DiagnozaDto diagnozaDto);

    void regjistroAlergjiOseVaksine(Long idPacienti, TeDhenatDto teDhenat);

    Vizita mbyllVizite(Long idVizite, Long idMjeku);

    Vizita shtoKorrigjim(Long idVizite, Long idMjeku, String arsyeja, String tekstiIRi);

    Historiku merrHistorikun(Long idPacienti, KontekstiKerkuesit kontekstiKerkuesit);
}
