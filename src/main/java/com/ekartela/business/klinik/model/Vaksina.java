package com.ekartela.business.klinik.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Vaksina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String lloji;
    private LocalDate data;
    private String doza;
    private String numriISerise;

    protected Vaksina() { }

    public Vaksina(String lloji, LocalDate data, String doza, String numriISerise) {
        this.lloji = lloji;
        this.data = data;
        this.doza = doza;
        this.numriISerise = numriISerise;
    }

    public Long getId() { return id; }
    public String getLloji() { return lloji; }
    public LocalDate getData() { return data; }
    public String getDoza() { return doza; }
    public String getNumriISerise() { return numriISerise; }
}
