package com.ekartela.business.recetat.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // lidhje me modulin Klinik vetem me id, pa lidhje te drejtperdrejte
    private Long idPacienti;
    private Long idMjeku;
    private Long idVizite;

    private LocalDateTime dataOra;
    private LocalDateTime vlefshmeriaDeri;

    @Enumerated(EnumType.STRING)
    private GjendjaRecetes gjendja;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "receta_id")
    private List<RreshtiIRecetes> rreshtat = new ArrayList<>();

    protected Receta() { }

    public Receta(Long idPacienti, Long idMjeku, Long idVizite) {
        this(idPacienti, idMjeku, idVizite, LocalDateTime.now());
    }

    // receta vlen 30 dite nga data e leshimit
    public Receta(Long idPacienti, Long idMjeku, Long idVizite, LocalDateTime dataOra) {
        this.idPacienti = idPacienti;
        this.idMjeku = idMjeku;
        this.idVizite = idVizite;
        this.dataOra = dataOra;
        this.vlefshmeriaDeri = dataOra.plusDays(30);
        this.gjendja = GjendjaRecetes.E_LESHUAR;
    }

    // para-kusti: receta eshte E_LESHUAR dhe ende nuk eshte dhene
    public void shtoRresht(RreshtiIRecetes r) {
        if (gjendja != GjendjaRecetes.E_LESHUAR) {
            throw new IllegalStateException("Rreshti shtohet vetem kur receta eshte E_LESHUAR.");
        }
        rreshtat.add(r);
    }

    // para-kusti: receta eshte E_LESHUAR dhe asnje rresht nuk eshte dhene; perdoret kur mjeku vendos NDRYSHON
    public void zevendesoRreshtat(List<RreshtiIRecetes> teRinj) {
        if (gjendja != GjendjaRecetes.E_LESHUAR || rreshtat.stream().anyMatch(RreshtiIRecetes::ngaDhene)) {
            throw new IllegalStateException("Receta ndryshohet vetem kur eshte E_LESHUAR dhe ende nuk eshte dhene.");
        }
        if (teRinj == null || teRinj.isEmpty()) {
            throw new IllegalArgumentException("Receta duhet te kete te pakten nje rresht.");
        }
        rreshtat.clear();
        rreshtat.addAll(teRinj);
    }

    // para-kusti: receta nuk eshte E_PERFUNDUAR
    public void anulo() {
        if (gjendja == GjendjaRecetes.E_PERFUNDUAR) {
            throw new IllegalStateException("Receta e perfunduar nuk mund te anulohet.");
        }
        gjendja = GjendjaRecetes.E_ANULUAR;
    }

    public boolean eshteEVlefshme() {
        return gjendja != GjendjaRecetes.E_ANULUAR && gjendja != GjendjaRecetes.E_PERFUNDUAR;
    }

    // pas cdo dhenie, gjendja behet E_DHENE_PJESERISHT ose E_DHENE_PLOTESISHT
    public void perditesoGjendjenPasDhenies() {
        boolean teGjithaPlote = rreshtat.stream().allMatch(RreshtiIRecetes::eDhenePlotesisht);
        gjendja = teGjithaPlote ? GjendjaRecetes.E_DHENE_PLOTESISHT : GjendjaRecetes.E_DHENE_PJESERISHT;
    }

    public boolean eshteESkaduar() {
        return LocalDateTime.now().isAfter(vlefshmeriaDeri);
    }

    public Long getId() { return id; }
    public Long getIdPacienti() { return idPacienti; }
    public Long getIdMjeku() { return idMjeku; }
    public Long getIdVizite() { return idVizite; }
    public LocalDateTime getDataOra() { return dataOra; }
    public LocalDateTime getVlefshmeriaDeri() { return vlefshmeriaDeri; }
    public GjendjaRecetes getGjendja() { return gjendja; }
    public List<RreshtiIRecetes> getRreshtat() { return List.copyOf(rreshtat); }
}
