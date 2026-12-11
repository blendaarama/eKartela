package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ekartela.business.recetat.model.Receta;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReceteSkadimTest {

    @Test
    void recetaERe_nukKaSkaduar() {
        assertFalse(new Receta(1L, 1L, 1L).eshteESkaduar());
    }

    @Test
    void recetaESkaduarPerfundohet() {
        Receta vjeter = new Receta(1L, 1L, 1L, LocalDateTime.now().minusDays(40));
        assertTrue(vjeter.perfundoNeseKaSkaduar());
        assertEquals(com.ekartela.business.recetat.model.GjendjaRecetes.E_PERFUNDUAR, vjeter.getGjendja());
        assertFalse(vjeter.eshteEVlefshme());

        Receta e_re = new Receta(1L, 1L, 1L);
        assertFalse(e_re.perfundoNeseKaSkaduar());
        assertEquals(com.ekartela.business.recetat.model.GjendjaRecetes.E_LESHUAR, e_re.getGjendja());
    }

    @Test
    void recetaE40DiteveKaSkaduar() {
        Receta r = new Receta(1L, 1L, 1L, LocalDateTime.now().minusDays(40));
        assertTrue(r.eshteESkaduar());
    }
}
