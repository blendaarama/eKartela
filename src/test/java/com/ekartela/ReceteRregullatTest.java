package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ekartela.business.klinik.model.Institucioni;
import com.ekartela.business.klinik.model.Mjeku;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.business.klinik.service.KartelaService;
import com.ekartela.business.recetat.model.Barnatorja;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import com.ekartela.business.recetat.model.Vendimi;
import com.ekartela.business.recetat.service.KerkesaRecete;
import com.ekartela.business.recetat.service.ReceteService;
import com.ekartela.business.recetat.service.RezultatiKontrollit;
import com.ekartela.data.klinik.InstitucioniRepository;
import com.ekartela.data.klinik.MjekuRepository;
import com.ekartela.data.klinik.PacientiRepository;
import com.ekartela.data.recetat.BarnatorjaRepository;
import com.ekartela.data.recetat.IlaciRepository;
import com.ekartela.data.recetat.ReceteRepository;
import com.ekartela.business.klinik.service.KerkesaTeDhenash;
import com.ekartela.business.klinik.service.KerkesaVizite;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// rregullat e recetes dhe te vizites qe nuk jane mbuluar te testet e tjera
@SpringBootTest
@Transactional
class ReceteRregullatTest {

    @Autowired KartelaService kartela;
    @Autowired ReceteService recete;
    @Autowired PacientiRepository pacientet;
    @Autowired MjekuRepository mjeket;
    @Autowired InstitucioniRepository institucionet;
    @Autowired IlaciRepository ilacet;
    @Autowired BarnatorjaRepository barnatoret;
    @Autowired ReceteRepository recetat;

    private Ilaci ilaci(String emri) {
        return ilacet.findAll().stream().filter(i -> i.getEmri().equals(emri)).findFirst().orElseThrow();
    }

    private Vizita vizitaERe(Pacienti p, Mjeku m) {
        Institucioni i = institucionet.findAll().get(0);
        return kartela.regjistroVizite(new KerkesaVizite(p.getId(), m.getId(), i.getId(), "kontroll", ""));
    }

    private RezultatiKontrollit kontrollo(Pacienti p, Mjeku m, Vizita v, String... emrat) {
        List<KerkesaRecete.Rresht> rreshtat = java.util.Arrays.stream(emrat)
                .map(e -> new KerkesaRecete.Rresht(ilaci(e).getId(), "1x3", 10)).toList();
        return recete.kontrolloRecete(new KerkesaRecete(p.getId(), m.getId(), v.getId(), rreshtat));
    }

    @Test
    void dyAlergjiDyParalajmerimeTeNjejtenRecete() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        kartela.regjistroAlergjiOseVaksine(p.getId(),
                new KerkesaTeDhenash("ALERGJI", "Penicilina", "e larte", "skuqje", "aktive", null, null, null, null));
        kartela.regjistroAlergjiOseVaksine(p.getId(),
                new KerkesaTeDhenash("ALERGJI", "Ibuprofen", "mesatare", "dhimbje", "aktive", null, null, null, null));
        Vizita v = vizitaERe(p, m);

        RezultatiKontrollit r = kontrollo(p, m, v, "Amoksicilin", "Ibuprofen");
        assertEquals(2, r.paralajmerimet().size());
    }

    @Test
    void dhenjaNukKalonSasineEMbetur() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        RezultatiKontrollit r = kontrollo(p, m, v, "Ibuprofen");
        Long idRresht = r.receta().getRreshtat().get(0).getId();
        Barnatorja b = barnatoret.findAll().get(0);

        assertThrows(IllegalArgumentException.class,
                () -> recete.regjistroDhenie(idRresht, b.getId(), 11, LocalDateTime.now(), null));
        assertThrows(IllegalArgumentException.class,
                () -> recete.regjistroDhenie(idRresht, b.getId(), 0, LocalDateTime.now(), null));
    }

    @Test
    void recetaESkaduarNukDhohet() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        Receta e = new Receta(p.getId(), m.getId(), v.getId(), LocalDateTime.now().minusDays(40));
        e.shtoRresht(new RreshtiIRecetes(ilaci("Ibuprofen"), "1x3", 10));
        Receta ruajtur = recetat.save(e);
        Long idRresht = ruajtur.getRreshtat().get(0).getId();
        Barnatorja b = barnatoret.findAll().get(0);

        assertThrows(IllegalStateException.class,
                () -> recete.regjistroDhenie(idRresht, b.getId(), 5, LocalDateTime.now(), null));
        assertEquals(com.ekartela.business.recetat.model.GjendjaRecetes.E_PERFUNDUAR,
                recetat.findById(ruajtur.getId()).orElseThrow().getGjendja());
    }

    @Test
    void vetemMjekuIVizitesEMbyll() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Mjeku tjeter = mjeket.save(new Mjeku("LIC-TEST-2", "Dyti", "Mjek", "Kirurgji"));
        Vizita v = vizitaERe(p, m);

        assertThrows(SecurityException.class, () -> kartela.mbyllVizite(v.getId(), tjeter.getId()));
        assertTrue(kartela.mbyllVizite(v.getId(), m.getId()).getGjendja().name().equals("E_MBYLLUR"));
    }

    @Test
    void korrigjimiVetemPasMbylljesDheVetemNgaMjekuIVizites() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Mjeku tjeter = mjeket.save(new Mjeku("LIC-TEST-3", "Treti", "Mjek", "Pediatri"));
        Vizita v = vizitaERe(p, m);

        assertThrows(IllegalStateException.class,
                () -> kartela.shtoKorrigjim(v.getId(), m.getId(), "gabim", "tekst i ri"));
        kartela.mbyllVizite(v.getId(), m.getId());
        assertThrows(SecurityException.class,
                () -> kartela.shtoKorrigjim(v.getId(), tjeter.getId(), "gabim", "tekst i ri"));
        assertEquals(1, kartela.shtoKorrigjim(v.getId(), m.getId(), "gabim", "tekst i ri").getKorrigjimet().size());
    }

    @Test
    void vendimiIPaekzistuarKthen404() {
        assertThrows(java.util.NoSuchElementException.class,
                () -> recete.regjistroVendim(999999L, Vendimi.VAZHDON, "arsye"));
    }
}
