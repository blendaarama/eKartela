package com.ekartela.business.klinik.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Pacienti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numriPersonal;
    private String emri;
    private String mbiemri;
    private LocalDate dataLindjes;
    private String gjinia;
    private String telefoni;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pacienti_id")
    private List<Alergjia> alergjite = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pacienti_id")
    private List<Vaksina> vaksinat = new ArrayList<>();

    protected Pacienti() { }

    public Pacienti(String numriPersonal, String emri, String mbiemri,
                    LocalDate dataLindjes, String gjinia, String telefoni) {
        this.numriPersonal = numriPersonal;
        this.emri = emri;
        this.mbiemri = mbiemri;
        this.dataLindjes = dataLindjes;
        this.gjinia = gjinia;
        this.telefoni = telefoni;
    }

    // e njejta alergji nuk regjistrohet dy here te i njejti pacient
    public void shtoAlergji(Alergjia a) {
        for (Alergjia ekzistuese : alergjite) {
            if (ekzistuese.getSubstanca().equalsIgnoreCase(a.getSubstanca().trim())) {
                throw new IllegalStateException("Alergjia ndaj " + a.getSubstanca() + " ekziston tashme.");
            }
        }
        alergjite.add(a);
    }
    public void shtoVaksine(Vaksina v) { vaksinat.add(v); }

    public Long getId() { return id; }
    public String getNumriPersonal() { return numriPersonal; }
    public String getEmri() { return emri; }
    public String getMbiemri() { return mbiemri; }
    public LocalDate getDataLindjes() { return dataLindjes; }
    public String getGjinia() { return gjinia; }
    public String getTelefoni() { return telefoni; }
    public List<Alergjia> getAlergjite() { return List.copyOf(alergjite); }
    public List<Vaksina> getVaksinat() { return List.copyOf(vaksinat); }
}
