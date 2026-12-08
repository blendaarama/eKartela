package com.ekartela.business.klinik.service;

import java.time.LocalDate;

// te dhenat per regjistrimin e pacientit, te pavarura nga shtresa e prezantimit
public record KerkesaPacienti(String numriPersonal, String emri, String mbiemri,
                              LocalDate dataLindjes, String gjinia, String telefoni) { }
