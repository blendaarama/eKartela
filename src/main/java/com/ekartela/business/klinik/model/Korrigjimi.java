package com.ekartela.business.klinik.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Korrigjimi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataOra;
    private String arsyeja;
    private String tekstiIRi;

    // Mjeku që e ka shkruar korrigjimin (Mjeku 1 --- 0..* Korrigjimi, "shkruan")
    @ManyToOne
    private Mjeku mjeku;

    protected Korrigjimi() { }

    public Korrigjimi(Mjeku mjeku, String arsyeja, String tekstiIRi) {
        this.mjeku = mjeku;
        this.arsyeja = arsyeja;
        this.tekstiIRi = tekstiIRi;
        this.dataOra = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public LocalDateTime getDataOra() { return dataOra; }
    public String getArsyeja() { return arsyeja; }
    public String getTekstiIRi() { return tekstiIRi; }
    public Mjeku getMjeku() { return mjeku; }
}
