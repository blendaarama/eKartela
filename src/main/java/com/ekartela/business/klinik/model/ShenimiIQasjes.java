package com.ekartela.business.klinik.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class ShenimiIQasjes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataOra;
    private String veprimi;
    private String arsyeja;

    // Pacienti kartela e të cilit është hapur ("kartela e hapur")
    @ManyToOne
    private Pacienti pacienti;

    // Mjeku që e ka hapur kartelën ("hap kartelen")
    @ManyToOne
    private Mjeku mjeku;

    protected ShenimiIQasjes() { }

    public ShenimiIQasjes(Pacienti pacienti, Mjeku mjeku, String veprimi, String arsyeja) {
        this.pacienti = pacienti;
        this.mjeku = mjeku;
        this.veprimi = veprimi;
        this.arsyeja = arsyeja;
        this.dataOra = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public LocalDateTime getDataOra() { return dataOra; }
    public String getVeprimi() { return veprimi; }
    public String getArsyeja() { return arsyeja; }
    public Pacienti getPacienti() { return pacienti; }
    public Mjeku getMjeku() { return mjeku; }
}
