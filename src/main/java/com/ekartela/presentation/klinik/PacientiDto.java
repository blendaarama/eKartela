package com.ekartela.presentation.klinik;

import java.time.LocalDate;

public record PacientiDto(String numriPersonal, String emri, String mbiemri,
                          LocalDate dataLindjes, String gjinia, String telefoni) { }
