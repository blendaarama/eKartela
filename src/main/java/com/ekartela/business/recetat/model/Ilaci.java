package com.ekartela.business.recetat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Ilaci {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String emri;
    private String substancaAktive;
    private String kodiATC;
    private String forma;
    private String fuqia;

    protected Ilaci() { }

    public Ilaci(String emri, String substancaAktive, String forma) {
        this(emri, substancaAktive, null, forma, null);
    }

    public Ilaci(String emri, String substancaAktive, String kodiATC, String forma, String fuqia) {
        this.emri = emri;
        this.substancaAktive = substancaAktive;
        this.kodiATC = kodiATC;
        this.forma = forma;
        this.fuqia = fuqia;
    }

    public Long getId() { return id; }
    public String getEmri() { return emri; }
    public String getSubstancaAktive() { return substancaAktive; }
    public String getKodiATC() { return kodiATC; }
    public String getForma() { return forma; }
    public String getFuqia() { return fuqia; }
}
