package com.ekartela.business.recetat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class ParalajmerimiRecetes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataOra;
    private String lloji;
    private String mesazhi;
    private String arsyejaVazhdimit;

    // vjen nga moduli Klinik, vetem me id
    private Long idAlergjia;

    // {xor}: ose idAlergjia ose nderveprimi
    @ManyToOne
    private NderveprimiBarnave nderveprimi;

    @Enumerated(EnumType.STRING)
    private Vendimi vendimi;

    @ManyToOne
    private Receta receta;

    protected ParalajmerimiRecetes() { }

    public ParalajmerimiRecetes(Receta receta, String lloji, Long idAlergjia,
                                NderveprimiBarnave nderveprimi, String mesazhi) {
        if ((idAlergjia == null) == (nderveprimi == null)) {
            throw new IllegalArgumentException("Paralajmerimi vjen ose nga alergjia ose nga nderveprimi.");
        }
        this.receta = receta;
        this.lloji = lloji;
        this.idAlergjia = idAlergjia;
        this.nderveprimi = nderveprimi;
        this.mesazhi = mesazhi;
        this.dataOra = LocalDateTime.now();
    }

    // kur vendimi eshte VAZHDON, arsyeja eshte e detyrueshme
    public void regjistroVendim(Vendimi v, String arsyeja) {
        if (v == null) {
            throw new IllegalArgumentException("Vendimi eshte i detyrueshem.");
        }
        if (v == Vendimi.VAZHDON && (arsyeja == null || arsyeja.isBlank())) {
            throw new IllegalArgumentException("Per VAZHDON arsyeja eshte e detyrueshme.");
        }
        this.vendimi = v;
        this.arsyejaVazhdimit = arsyeja;
    }

    public Long getId() { return id; }
    public LocalDateTime getDataOra() { return dataOra; }
    public String getLloji() { return lloji; }
    public String getMesazhi() { return mesazhi; }
    public String getArsyejaVazhdimit() { return arsyejaVazhdimit; }
    public Long getIdAlergjia() { return idAlergjia; }
    public NderveprimiBarnave getNderveprimi() { return nderveprimi; }
    public Vendimi getVendimi() { return vendimi; }
    public Receta getReceta() { return receta; }
}
