package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.klinik.api.KontekstKlinik.AlergjiaPamje;
import com.ekartela.business.klinik.model.GjendjaVizites;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import com.ekartela.business.recetat.siguria.RregulliAlergjise;
import java.util.List;
import org.junit.jupiter.api.Test;

// rregulli i alergjise pa baze te dhenash
class RregulliAlergjiseTest {

    private final RregulliAlergjise rregulli = new RregulliAlergjise();

    private Receta recete(Ilaci... ilacet) {
        Receta r = new Receta(1L, 1L, 1L);
        for (Ilaci i : ilacet) {
            r.shtoRresht(new RreshtiIRecetes(i, "1x3", 10));
        }
        return r;
    }

    private KontekstKlinik konteksti(AlergjiaPamje... alergjite) {
        return new KontekstKlinik(1L, 1L, GjendjaVizites.NE_PROCES, List.of(), List.of(alergjite));
    }

    private final Ilaci amoksicilin = new Ilaci("Amoksicilin", "Penicilina", "kapsula");
    private final Ilaci ibuprofen = new Ilaci("Ibuprofen", "Ibuprofen", "tableta");

    @Test
    void substancaQePerputhetDonParalajmerim() {
        List<ParalajmerimiRecetes> p = rregulli.vlereso(recete(amoksicilin),
                konteksti(new AlergjiaPamje(5L, "Penicilina", "e larte", "skuqje")));
        assertEquals(1, p.size());
        assertEquals("ALERGJI", p.get(0).getLloji());
        // mesazhi tregon edhe ashpersine dhe reaksionin
        assertTrue(p.get(0).getMesazhi().contains("ashpersia: e larte"));
        assertTrue(p.get(0).getMesazhi().contains("reaksioni: skuqje"));
    }

    @Test
    void substancaTjeterNukDonParalajmerim() {
        List<ParalajmerimiRecetes> p = rregulli.vlereso(recete(ibuprofen),
                konteksti(new AlergjiaPamje(5L, "Penicilina", "e larte", "skuqje")));
        assertTrue(p.isEmpty());
    }

    @Test
    void shkronjatEMedhaDheHapesiratNukJaneProblem() {
        List<ParalajmerimiRecetes> p = rregulli.vlereso(recete(amoksicilin),
                konteksti(new AlergjiaPamje(5L, " PENICILINA ", "e larte", "skuqje")));
        assertEquals(1, p.size());
    }

    @Test
    void dyAlergjiDyIlaceDyParalajmerime() {
        List<ParalajmerimiRecetes> p = rregulli.vlereso(recete(amoksicilin, ibuprofen),
                konteksti(new AlergjiaPamje(5L, "Penicilina", "e larte", "skuqje"),
                        new AlergjiaPamje(6L, "Ibuprofen", "mesatare", "dhimbje")));
        assertEquals(2, p.size());
    }

    @Test
    void pacientiPaAlergjiNukPaParalajmerim() {
        assertTrue(rregulli.vlereso(recete(amoksicilin), konteksti()).isEmpty());
    }

    @Test
    void dozaEBosheRefuzohet() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new RreshtiIRecetes(amoksicilin, " ", 10));
    }
}
