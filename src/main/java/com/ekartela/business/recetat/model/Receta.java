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
    private int rimbushjetELejuara;

    @Enumerated(EnumType.STRING)
    private GjendjaRecetes gjendja;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "receta_id")
    private List<RreshtiIRecetes> rreshtat = new ArrayList<>();

    protected Receta() { }

    public Receta(Long idPacienti, Long idMjeku, Long idVizite) {
        this(idPacienti, idMjeku, idVizite, LocalDateTime.now(), 0);
    }

    public Receta(Long idPacienti, Long idMjeku, Long idVizite, LocalDateTime dataOra) {
        this(idPacienti, idMjeku, idVizite, dataOra, 0);
    }

    // receta vlen 30 dite nga data e leshimit; rimbushjet e lejuara nuk jane negative
    public Receta(Long idPacienti, Long idMjeku, Long idVizite, LocalDateTime dataOra, int rimbushjetELejuara) {
        if (rimbushjetELejuara < 0) {
            throw new IllegalArgumentException("Rimbushjet e lejuara nuk mund te jene negative.");
        }
        this.rimbushjetELejuara = rimbushjetELejuara;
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

    // para-kusti: receta eshte NE_PRITJE ose E_LESHUAR dhe asnje rresht nuk eshte dhene; perdoret kur mjeku vendos NDRYSHON
    public void zevendesoRreshtat(List<RreshtiIRecetes> teRinj) {
        if ((gjendja != GjendjaRecetes.NE_PRITJE && gjendja != GjendjaRecetes.E_LESHUAR)
                || rreshtat.stream().anyMatch(RreshtiIRecetes::ngaDhene)) {
            throw new IllegalStateException("Receta ndryshohet vetem kur pret vendimin ose eshte E_LESHUAR dhe ende nuk eshte dhene.");
        }
        if (teRinj == null || teRinj.isEmpty()) {
            throw new IllegalArgumentException("Receta duhet te kete te pakten nje rresht.");
        }
        rreshtat.clear();
        rreshtat.addAll(teRinj);
    }

    // kontrolli gjeti rrezik: receta pret vendimin e mjekut
    public void vendosNePritje() {
        if (gjendja != GjendjaRecetes.E_LESHUAR && gjendja != GjendjaRecetes.NE_PRITJE) {
            throw new IllegalStateException("Vetem receta e re mund te vihet ne pritje.");
        }
        gjendja = GjendjaRecetes.NE_PRITJE;
    }

    // mjeku vendosi VAZHDON per te gjitha paralajmerimet, ose kontrolli i ri nuk gjeti rrezik
    public void lesho() {
        if (gjendja != GjendjaRecetes.NE_PRITJE && gjendja != GjendjaRecetes.E_LESHUAR) {
            throw new IllegalStateException("Vetem receta ne pritje mund te leshohet.");
        }
        gjendja = GjendjaRecetes.E_LESHUAR;
    }

    // para-kusti: receta nuk eshte E_PERFUNDUAR
    public void anulo() {
        if (gjendja == GjendjaRecetes.E_PERFUNDUAR) {
            throw new IllegalStateException("Receta e perfunduar nuk mund te anulohet.");
        }
        gjendja = GjendjaRecetes.E_ANULUAR;
    }

    public boolean eshteEVlefshme() {
        return gjendja != GjendjaRecetes.E_ANULUAR && gjendja != GjendjaRecetes.E_PERFUNDUAR
                && gjendja != GjendjaRecetes.NE_PRITJE;
    }

    // pas cdo dhenie, gjendja behet E_DHENE_PJESERISHT ose E_DHENE_PLOTESISHT
    public void perditesoGjendjenPasDhenies() {
        boolean teGjithaPlote = rreshtat.stream().allMatch(RreshtiIRecetes::eDhenePlotesisht);
        gjendja = teGjithaPlote ? GjendjaRecetes.E_DHENE_PLOTESISHT : GjendjaRecetes.E_DHENE_PJESERISHT;
    }

    // kur kalon afati, receta perfundon (pervec kur eshte anuluar); kthen true nese gjendja ndryshoi
    public boolean perfundoNeseKaSkaduar() {
        if (eshteESkaduar() && gjendja != GjendjaRecetes.E_ANULUAR && gjendja != GjendjaRecetes.E_PERFUNDUAR) {
            gjendja = GjendjaRecetes.E_PERFUNDUAR;
            return true;
        }
        return false;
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
    public int getRimbushjetELejuara() { return rimbushjetELejuara; }
    public GjendjaRecetes getGjendja() { return gjendja; }
    public List<RreshtiIRecetes> getRreshtat() { return List.copyOf(rreshtat); }
}
