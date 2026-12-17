package com.ekartela.business.recetat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class NderveprimiBarnave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ashpersia;
    private String pershkrimi;
    private String rekomandimi;
    private String burimi;

    @ManyToOne
    private Ilaci ilaciA;

    @ManyToOne
    private Ilaci ilaciB;

    protected NderveprimiBarnave() { }

    public NderveprimiBarnave(Ilaci ilaciA, Ilaci ilaciB, String ashpersia, String pershkrimi) {
        this(ilaciA, ilaciB, ashpersia, pershkrimi, null, null);
    }

    public NderveprimiBarnave(Ilaci ilaciA, Ilaci ilaciB, String ashpersia, String pershkrimi,
                              String rekomandimi, String burimi) {
        this.ilaciA = ilaciA;
        this.ilaciB = ilaciB;
        this.ashpersia = ashpersia;
        this.pershkrimi = pershkrimi;
        this.rekomandimi = rekomandimi;
        this.burimi = burimi;
    }

    // true nese ky nderveprim vlen per te dy ilaçet, ne cdo renditje
    public boolean perfshin(Ilaci x, Ilaci y) {
        return (ilaciA.getId().equals(x.getId()) && ilaciB.getId().equals(y.getId()))
                || (ilaciA.getId().equals(y.getId()) && ilaciB.getId().equals(x.getId()));
    }

    public Long getId() { return id; }
    public String getAshpersia() { return ashpersia; }
    public String getPershkrimi() { return pershkrimi; }
    public String getRekomandimi() { return rekomandimi; }
    public String getBurimi() { return burimi; }
    public Ilaci getIlaciA() { return ilaciA; }
    public Ilaci getIlaciB() { return ilaciB; }
}
