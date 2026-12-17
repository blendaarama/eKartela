package com.ekartela.business.recetat.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
public class RreshtiIRecetes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String doza;
    private int sasia;
    private int sasiaEMbetur;
    private String udhezimet;
    private String kohezgjatja;

    @ManyToOne
    private Ilaci ilaci;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "rreshti_id")
    private List<Dhenia> dhenijet = new ArrayList<>();

    protected RreshtiIRecetes() { }

    public RreshtiIRecetes(Ilaci ilaci, String doza, int sasia) {
        this(ilaci, doza, sasia, null, null);
    }

    public RreshtiIRecetes(Ilaci ilaci, String doza, int sasia, String udhezimet, String kohezgjatja) {
        if (ilaci == null) {
            throw new IllegalArgumentException("Rreshti duhet te ket ilac.");
        }
        if (sasia <= 0) {
            throw new IllegalArgumentException("Sasia duhet te jete pozitive.");
        }
        if (doza == null || doza.isBlank()) {
            throw new IllegalArgumentException("Doza eshte e detyrueshme.");
        }
        this.ilaci = ilaci;
        this.doza = doza;
        this.sasia = sasia;
        this.sasiaEMbetur = sasia;
        this.udhezimet = udhezimet;
        this.kohezgjatja = kohezgjatja;
    }

    // regjistron nje dhenie dhe zvogelon sasine e mbetur
    public void shtoDhenie(Dhenia d) {
        if (d.getSasia() <= 0) {
            throw new IllegalArgumentException("Sasia e dhene duhet te jete pozitive.");
        }
        if (d.getSasia() > sasiaEMbetur) {
            throw new IllegalArgumentException("Sasia e dhene e kalon sasine e mbetur.");
        }
        dhenijet.add(d);
        sasiaEMbetur -= d.getSasia();
    }

    public boolean ngaDhene() { return sasiaEMbetur < sasia; }
    public boolean eDhenePlotesisht() { return sasiaEMbetur == 0; }

    public Long getId() { return id; }
    public String getDoza() { return doza; }
    public int getSasia() { return sasia; }
    public int getSasiaEMbetur() { return sasiaEMbetur; }
    public String getUdhezimet() { return udhezimet; }
    public String getKohezgjatja() { return kohezgjatja; }
    public Ilaci getIlaci() { return ilaci; }
    public List<Dhenia> getDhenijet() { return List.copyOf(dhenijet); }
}
