package com.ekartela.business.klinik.api;

public interface KontekstKlinikApi {

    KontekstKlinik merrKontekstinKlinik(Long idPacienti, Long idVizite,
                                        KontekstiKerkuesit kontekstiKerkuesit);
}
