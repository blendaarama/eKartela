package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ekartela.business.klinik.model.Institucioni;
import com.ekartela.business.klinik.model.Mjeku;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.business.klinik.service.KartelaService;
import com.ekartela.business.klinik.service.KerkesaVizite;
import com.ekartela.business.recetat.model.Barnatorja;
import com.ekartela.business.recetat.model.Dhenia;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import com.ekartela.business.recetat.service.KerkesaRecete;
import com.ekartela.business.recetat.service.ReceteService;
import com.ekartela.business.recetat.service.RezultatiKontrollit;
import com.ekartela.data.klinik.InstitucioniRepository;
import com.ekartela.data.klinik.MjekuRepository;
import com.ekartela.data.klinik.PacientiRepository;
import com.ekartela.data.recetat.IlaciRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// atributet e modelit konceptual qe ruhen ne klasat e modulit Recetat
@SpringBootTest
@Transactional
class AtributetEModelitTest {

    @Autowired KartelaService kartela;
    @Autowired ReceteService recete;
    @Autowired PacientiRepository pacientet;
    @Autowired MjekuRepository mjeket;
    @Autowired InstitucioniRepository institucionet;
    @Autowired IlaciRepository ilacet;

    private Ilaci ilaci(String emri) {
        return ilacet.findAll().stream().filter(i -> i.getEmri().equals(emri)).findFirst().orElseThrow();
    }

    private Vizita vizitaERe() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Institucioni i = institucionet.findAll().get(0);
        return kartela.regjistroVizite(new KerkesaVizite(p.getId(), m.getId(), i.getId(), "kontroll", ""));
    }

    @Test
    void ilaciKaKodinATCdheFuqine() {
        Ilaci a = ilaci("Amoksicilin");
        assertEquals("J01CA04", a.getKodiATC());
        assertEquals("500 mg", a.getFuqia());
    }

    @Test
    void recetaRuanRimbushjetUdhezimetDheKohezgjatjen() {
        Vizita v = vizitaERe();
        KerkesaRecete.Rresht rresht = new KerkesaRecete.Rresht(ilaci("Ibuprofen").getId(), "1x3", 10,
                "pas ngrenies", "7 dite");
        RezultatiKontrollit r = recete.kontrolloRecete(new KerkesaRecete(v.getPacienti().getId(),
                v.getMjeku().getId(), v.getId(), 2, List.of(rresht)));

        assertEquals(2, r.receta().getRimbushjetELejuara());
        RreshtiIRecetes ruajtur = r.receta().getRreshtat().get(0);
        assertEquals("pas ngrenies", ruajtur.getUdhezimet());
        assertEquals("7 dite", ruajtur.getKohezgjatja());
    }

    @Test
    void rimbushjetNegativeRefuzohen() {
        assertThrows(IllegalArgumentException.class,
                () -> new Receta(1L, 1L, 1L, LocalDateTime.now(), -1));
    }

    @Test
    void dheniaRuanZevendesimin() {
        Barnatorja b = new Barnatorja("Barnatore", "Prishtine");
        assertEquals("Ibuprofen gjenerik", new Dhenia(b, 5, LocalDateTime.now(), "Ibuprofen gjenerik").getZevendesim());
        assertNull(new Dhenia(b, 5, LocalDateTime.now()).getZevendesim());
    }

    @Test
    void paralajmerimiINderveprimitPermbanRekomandimin() {
        Vizita v = vizitaERe();
        List<KerkesaRecete.Rresht> rreshtat = List.of(
                new KerkesaRecete.Rresht(ilaci("Ibuprofen").getId(), "1x3", 10),
                new KerkesaRecete.Rresht(ilaci("Aspirin").getId(), "1x1", 10));
        RezultatiKontrollit r = recete.kontrolloRecete(new KerkesaRecete(v.getPacienti().getId(),
                v.getMjeku().getId(), v.getId(), rreshtat));

        assertTrue(r.paralajmerimet().stream()
                .anyMatch(p -> p.getMesazhi().contains("rekomandimi: shmangni perdorimin e njekohshem")));
    }
}
