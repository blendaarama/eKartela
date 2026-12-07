package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ekartela.business.klinik.model.Diagnoza;
import com.ekartela.business.klinik.model.GjendjaVizites;
import com.ekartela.business.klinik.model.Institucioni;
import com.ekartela.business.klinik.model.Korrigjimi;
import com.ekartela.business.klinik.model.Mjeku;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.model.Vizita;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VizitaTest {

    private Vizita vizita;
    private Mjeku mjeku;

    @BeforeEach
    void pergatit() {
        Pacienti pacienti = new Pacienti("1", "A", "B", LocalDate.of(1990, 1, 1), "F", "044");
        mjeku = new Mjeku("L1", "C", "D", "X");
        vizita = new Vizita(pacienti, mjeku, new Institucioni("I", "L", "Q"), "kontroll", "");
    }

    @Test
    void vizitaFillonNeProces() {
        assertEquals(GjendjaVizites.NE_PROCES, vizita.getGjendja());
        assertTrue(vizita.eshteNeProces());
    }

    @Test
    void mbyllEShndronGjendjen() {
        vizita.mbyll();
        assertTrue(vizita.eshteEMbyllur());
    }

    @Test
    void nukMbyllet2Here() {
        vizita.mbyll();
        assertThrows(IllegalStateException.class, vizita::mbyll);
    }

    @Test
    void diagnozaNukShtohetPasMbylljes() {
        vizita.mbyll();
        Diagnoza d = new Diagnoza("J03", "Tonsilit", "aktive", LocalDate.now());
        assertThrows(IllegalStateException.class, () -> vizita.shtoDiagnoze(d));
    }

    @Test
    void korrigjimiVetemPasMbylljes() {
        Korrigjimi k = new Korrigjimi(mjeku, "gabim shkrimi", "teksti i ri");
        assertThrows(IllegalStateException.class, () -> vizita.shtoKorrigjim(k));
        vizita.mbyll();
        vizita.shtoKorrigjim(k);
        assertEquals(1, vizita.getKorrigjimet().size());
    }
}
