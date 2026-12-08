package com.ekartela.business.klinik.service;

import java.time.LocalDate;

// te dhenat per alergji ose vaksine, te pavarura nga shtresa e prezantimit
public record KerkesaTeDhenash(String lloji,
                               String substanca, String ashpersia, String reaksioni, String statusi,
                               String llojiVaksines, LocalDate data, String doza, String numriISerise) { }
