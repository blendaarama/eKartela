package com.ekartela.business.klinik.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Institucioni {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String emri;
    private String lloji;
    private String qyteti;

    protected Institucioni() { }

    public Institucioni(String emri, String lloji, String qyteti) {
        this.emri = emri;
        this.lloji = lloji;
        this.qyteti = qyteti;
    }

    public Long getId() { return id; }
    public String getEmri() { return emri; }
    public String getLloji() { return lloji; }
    public String getQyteti() { return qyteti; }
}
