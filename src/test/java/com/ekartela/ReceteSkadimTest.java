package com.ekartela;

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
    void recetaE40DiteveKaSkaduar() {
        Receta r = new Receta(1L, 1L, 1L, LocalDateTime.now().minusDays(40));
        assertTrue(r.eshteESkaduar());
    }
}
