package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.NderveprimiBarnave;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.Vendimi;
import com.ekartela.business.recetat.siguria.ParalajmerimiFactory;
import org.junit.jupiter.api.Test;

class ParalajmerimiFactoryTest {

    private final Receta receta = new Receta(1L, 1L, 1L);

    @Test
    void nga_alergjia_ka_vetem_idAlergjia() {
        ParalajmerimiRecetes p = ParalajmerimiFactory.ngaAlergjia(receta, 7L, "alergji");
        assertEquals("ALERGJI", p.getLloji());
        assertEquals(7L, p.getIdAlergjia());
        assertNull(p.getNderveprimi());
    }

    @Test
    void nga_nderveprimi_ka_vetem_nderveprim() {
        NderveprimiBarnave n = new NderveprimiBarnave(new Ilaci("A", "a", "t"), new Ilaci("B", "b", "t"), "e larte", "x");
        ParalajmerimiRecetes p = ParalajmerimiFactory.ngaNderveprimi(receta, n, "nderveprim");
        assertEquals("NDERVEPRIM", p.getLloji());
        assertNull(p.getIdAlergjia());
    }

    @Test
    void xorMbrohetNeKonstruktor() {
        assertThrows(IllegalArgumentException.class,
                () -> new ParalajmerimiRecetes(receta, "ALERGJI", null, null, "asnje"));
    }

    @Test
    void vazhdonKerkonArsye() {
        ParalajmerimiRecetes p = ParalajmerimiFactory.ngaAlergjia(receta, 1L, "m");
        assertThrows(IllegalArgumentException.class, () -> p.regjistroVendim(Vendimi.VAZHDON, " "));
        p.regjistroVendim(Vendimi.VAZHDON, "benefiti me i madh");
        assertEquals(Vendimi.VAZHDON, p.getVendimi());
    }
}
