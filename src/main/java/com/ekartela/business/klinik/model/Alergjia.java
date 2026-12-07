package com.ekartela.business.klinik.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Alergjia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String substanca;
    private String ashpersia;
    private String reaksioni;
    private String statusi;

    protected Alergjia() { }

    public Alergjia(String substanca, String ashpersia, String reaksioni, String statusi) {
        this.substanca = substanca;
        this.ashpersia = ashpersia;
        this.reaksioni = reaksioni;
        this.statusi = statusi;
    }

    public Long getId() { return id; }
    public String getSubstanca() { return substanca; }
    public String getAshpersia() { return ashpersia; }
    public String getReaksioni() { return reaksioni; }
    public String getStatusi() { return statusi; }
}
