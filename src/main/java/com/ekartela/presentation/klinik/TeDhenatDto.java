package com.ekartela.presentation.klinik;

import java.time.LocalDate;

public record TeDhenatDto(String lloji,
                          String substanca, String ashpersia, String reaksioni, String statusi,
                          String llojiVaksines, LocalDate data, String doza, String numriISerise) { }
