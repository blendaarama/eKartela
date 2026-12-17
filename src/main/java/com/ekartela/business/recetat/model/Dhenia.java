package com.ekartela.business.recetat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Dhenia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int sasia;
    private LocalDateTime dataOra;
    // ilaci zevendesues, kur barnatorja jep ilac tjeter me te njejten lende; null kur nuk ka zevendesim
    private String zevendesim;

    @ManyToOne
    private Barnatorja barnatorja;

    protected Dhenia() { }

    public Dhenia(Barnatorja barnatorja, int sasia, LocalDateTime dataOra) {
        this(barnatorja, sasia, dataOra, null);
    }

    public Dhenia(Barnatorja barnatorja, int sasia, LocalDateTime dataOra, String zevendesim) {
        this.barnatorja = barnatorja;
        this.sasia = sasia;
        this.dataOra = dataOra;
        this.zevendesim = zevendesim;
    }

    public Long getId() { return id; }
    public int getSasia() { return sasia; }
    public LocalDateTime getDataOra() { return dataOra; }
    public Barnatorja getBarnatorja() { return barnatorja; }
    public String getZevendesim() { return zevendesim; }
}
