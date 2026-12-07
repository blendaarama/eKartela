package com.ekartela.business.klinik.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Diagnoza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String kodiICD10;
    private String pershkrimi;
    private String statusi;
    private LocalDate data;

    protected Diagnoza() { }

    public Diagnoza(String kodiICD10, String pershkrimi, String statusi, LocalDate data) {
        this.kodiICD10 = kodiICD10;
        this.pershkrimi = pershkrimi;
        this.statusi = statusi;
        this.data = data;
    }

    public Long getId() { return id; }
    public String getKodiICD10() { return kodiICD10; }
    public String getPershkrimi() { return pershkrimi; }
    public String getStatusi() { return statusi; }
    public LocalDate getData() { return data; }
}
