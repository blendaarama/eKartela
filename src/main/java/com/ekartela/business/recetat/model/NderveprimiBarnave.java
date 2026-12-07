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

    @ManyToOne
    private Ilaci ilaciA;

    @ManyToOne
    private Ilaci ilaciB;

    protected NderveprimiBarnave() { }

    public NderveprimiBarnave(Ilaci ilaciA, Ilaci ilaciB, String ashpersia, String pershkrimi) {
        this.ilaciA = ilaciA;
        this.ilaciB = ilaciB;
        this.ashpersia = ashpersia;
        this.pershkrimi = pershkrimi;
    }

    // true nese ky nderveprim vlen per te dy ilaçet, ne cdo renditje
    public boolean perfshin(Ilaci x, Ilaci y) {
        return (ilaciA.getId().equals(x.getId()) && ilaciB.getId().equals(y.getId()))
                || (ilaciA.getId().equals(y.getId()) && ilaciB.getId().equals(x.getId()));
    }

    public Long getId() { return id; }
    public String getAshpersia() { return ashpersia; }
    public String getPershkrimi() { return pershkrimi; }
    public Ilaci getIlaciA() { return ilaciA; }
    public Ilaci getIlaciB() { return ilaciB; }
}
