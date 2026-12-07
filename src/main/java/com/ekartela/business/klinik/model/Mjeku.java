package com.ekartela.business.klinik.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Mjeku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numriLicences;
    private String emri;
    private String mbiemri;
    private String specializimi;

    protected Mjeku() { }

    public Mjeku(String numriLicences, String emri, String mbiemri, String specializimi) {
        this.numriLicences = numriLicences;
        this.emri = emri;
        this.mbiemri = mbiemri;
        this.specializimi = specializimi;
    }

    public Long getId() { return id; }
    public String getNumriLicences() { return numriLicences; }
    public String getEmri() { return emri; }
    public String getMbiemri() { return mbiemri; }
    public String getSpecializimi() { return specializimi; }
}
