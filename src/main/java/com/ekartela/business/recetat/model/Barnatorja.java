package com.ekartela.business.recetat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Barnatorja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String emri;
    private String qyteti;

    protected Barnatorja() { }

    public Barnatorja(String emri, String qyteti) {
        this.emri = emri;
        this.qyteti = qyteti;
    }

    public Long getId() { return id; }
    public String getEmri() { return emri; }
    public String getQyteti() { return qyteti; }
}
