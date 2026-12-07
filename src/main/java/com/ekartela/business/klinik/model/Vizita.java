package com.ekartela.business.klinik.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Vizita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataOra;
    private String arsyeja;

    @Enumerated(EnumType.STRING)
    private GjendjaVizites gjendja;

    private String shenimiKlinik;

    // Pacienti 1 --- 0..* Vizita ("ka")
    @ManyToOne
    private Pacienti pacienti;

    // Mjeku 1 --- 0..* Vizita ("kryen")
    @ManyToOne
    private Mjeku mjeku;

    // Institucioni 1 --- 0..* Vizita ("zhvillohet në")
    @ManyToOne
    private Institucioni institucioni;

    // Vizita 1 --- 0..* Diagnoza ("përmban")
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "vizita_id")
    private List<Diagnoza> diagnozat = new ArrayList<>();

    // Vizita 1 --- 0..* Korrigjimi ("korrigjohet me")
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "vizita_id")
    private List<Korrigjimi> korrigjimet = new ArrayList<>();

    protected Vizita() { }

    public Vizita(Pacienti pacienti, Mjeku mjeku, Institucioni institucioni,
                  String arsyeja, String shenimiKlinik) {
        this.pacienti = pacienti;
        this.mjeku = mjeku;
        this.institucioni = institucioni;
        this.arsyeja = arsyeja;
        this.shenimiKlinik = shenimiKlinik;
        this.dataOra = LocalDateTime.now();
        this.gjendja = GjendjaVizites.NE_PROCES;
    }

    // Para-kushti: vizita është NE_PROCES. Pas-kushti: diagnoza shtohet, gjendja mbetet NE_PROCES.
    public void shtoDiagnoze(Diagnoza d) {
        if (!eshteNeProces()) {
            throw new IllegalStateException("Diagnoza shtohet vetëm kur vizita është NE_PROCES.");
        }
        if (d.getKodiICD10() == null || d.getKodiICD10().isBlank()
                || d.getPershkrimi() == null || d.getPershkrimi().isBlank()) {
            throw new IllegalArgumentException("Diagnoza duhet të ketë kod ICD-10 dhe përshkrim.");
        }
        diagnozat.add(d);
    }

    // Para-kushti: vizita është NE_PROCES. Pas-kushti: gjendja është E_MBYLLUR.
    public void mbyll() {
        if (!eshteNeProces()) {
            throw new IllegalStateException("Vetëm një vizitë NE_PROCES mund të mbyllet.");
        }
        this.gjendja = GjendjaVizites.E_MBYLLUR;
    }

    // Para-kushti: vizita është E_MBYLLUR; k ka arsye dhe tekst të ri.
    // Pas-kushti: k shtohet; diagnozat origjinale nuk ndryshojnë.
    public void shtoKorrigjim(Korrigjimi k) {
        if (!eshteEMbyllur()) {
            throw new IllegalStateException("Korrigjimi shtohet vetëm kur vizita është E_MBYLLUR.");
        }
        if (k.getArsyeja() == null || k.getArsyeja().isBlank()
                || k.getTekstiIRi() == null || k.getTekstiIRi().isBlank()) {
            throw new IllegalArgumentException("Korrigjimi duhet të ketë arsye dhe tekst të ri.");
        }
        korrigjimet.add(k);
    }

    public boolean eshteNeProces() { return gjendja == GjendjaVizites.NE_PROCES; }
    public boolean eshteEMbyllur() { return gjendja == GjendjaVizites.E_MBYLLUR; }

    public Long getId() { return id; }
    public LocalDateTime getDataOra() { return dataOra; }
    public String getArsyeja() { return arsyeja; }
    public GjendjaVizites getGjendja() { return gjendja; }
    public String getShenimiKlinik() { return shenimiKlinik; }
    public Pacienti getPacienti() { return pacienti; }
    public Mjeku getMjeku() { return mjeku; }
    public Institucioni getInstitucioni() { return institucioni; }
    public List<Diagnoza> getDiagnozat() { return List.copyOf(diagnozat); }
    public List<Korrigjimi> getKorrigjimet() { return List.copyOf(korrigjimet); }
}
