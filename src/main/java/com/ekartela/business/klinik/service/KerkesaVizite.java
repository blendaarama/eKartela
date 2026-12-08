package com.ekartela.business.klinik.service;

// te dhenat per regjistrimin e vizites, te pavarura nga shtresa e prezantimit
public record KerkesaVizite(Long idPacienti, Long idMjeku, Long idInstitucioni,
                            String arsyeja, String shenimiKlinik) { }
