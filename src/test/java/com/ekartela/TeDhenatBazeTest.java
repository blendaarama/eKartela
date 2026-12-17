package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.service.KartelaService;
import com.ekartela.business.recetat.service.ReceteService;
import com.ekartela.business.klinik.service.KerkesaPacienti;
import com.ekartela.business.klinik.service.KerkesaTeDhenash;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// pacientet, ilacet dhe alergjite: rregullat e thjeshta qe nuk duhet te thyhen
@SpringBootTest
@Transactional
class TeDhenatBazeTest {

    @Autowired KartelaService kartela;
    @Autowired ReceteService recete;

    private Pacienti pacientIRi(String nr) {
        return kartela.regjistroPacient(new KerkesaPacienti(nr, "Ana", "Test", null, "F", null));
    }

    @Test
    void pacientiIRiShtohetDheDuketeListe() {
        Pacienti p = pacientIRi("2000000001");
        assertTrue(kartela.listoPacientet().stream().anyMatch(x -> x.getId().equals(p.getId())));
    }

    @Test
    void numriPersonalNukPerseritet() {
        pacientIRi("2000000002");
        assertThrows(IllegalStateException.class, () -> pacientIRi("2000000002"));
    }

    @Test
    void pacientiPaEmerKerkonEmer() {
        assertThrows(IllegalArgumentException.class,
                () -> kartela.regjistroPacient(new KerkesaPacienti("2000000003", " ", "Test", null, null, null)));
    }

    @Test
    void alergjiaNukRegjistrohetDyHere() {
        Pacienti p = pacientIRi("2000000004");
        KerkesaTeDhenash alergji = new KerkesaTeDhenash("ALERGJI", "Penicilina", "e larte", "skuqje", "aktive",
                null, null, null, null);
        kartela.regjistroAlergjiOseVaksine(p.getId(), alergji);
        assertThrows(IllegalStateException.class, () -> kartela.regjistroAlergjiOseVaksine(p.getId(), alergji));
    }

    @Test
    void hapesiratNeFundHiqen() {
        Pacienti p = pacientIRi("2000000005");
        kartela.regjistroAlergjiOseVaksine(p.getId(),
                new KerkesaTeDhenash("ALERGJI", "Penicilina ", "e larte", "skuqje", "aktive", null, null, null, null));
        assertEquals("Penicilina", kartela.listoPacientet().stream()
                .filter(x -> x.getId().equals(p.getId())).findFirst().orElseThrow()
                .getAlergjite().get(0).getSubstanca());
    }

    @Test
    void ilaciIRiShtohetPorNukPerseritet() {
        int para = recete.listoIlacet().size();
        recete.regjistroIlac("Paracetamol", "Paracetamol", "N02BE01", "tableta", "500 mg");
        assertEquals(para + 1, recete.listoIlacet().size());
        assertThrows(IllegalStateException.class, () -> recete.regjistroIlac("paracetamol", "Paracetamol", "N02BE01", "tableta", "500 mg"));
    }
}
