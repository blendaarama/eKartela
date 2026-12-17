package com.ekartela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ekartela.business.klinik.model.Institucioni;
import com.ekartela.business.klinik.model.Mjeku;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.business.klinik.service.KartelaService;
import com.ekartela.business.recetat.model.Barnatorja;
import com.ekartela.business.recetat.model.GjendjaRecetes;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.Vendimi;
import com.ekartela.business.recetat.service.KerkesaRecete;
import com.ekartela.business.recetat.service.ReceteService;
import com.ekartela.business.recetat.service.RezultatiKontrollit;
import com.ekartela.data.klinik.InstitucioniRepository;
import com.ekartela.data.klinik.MjekuRepository;
import com.ekartela.data.klinik.PacientiRepository;
import com.ekartela.data.recetat.BarnatorjaRepository;
import com.ekartela.data.recetat.IlaciRepository;
import com.ekartela.business.klinik.service.KerkesaTeDhenash;
import com.ekartela.business.klinik.service.KerkesaVizite;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// provon te dy modulet bashke, me te dhenat testuese nga TeDhenatFillestare
@SpringBootTest
@Transactional
class RrjedhaEModuleveTest {

    @Autowired KartelaService kartela;
    @Autowired ReceteService recete;
    @Autowired PacientiRepository pacientet;
    @Autowired MjekuRepository mjeket;
    @Autowired InstitucioniRepository institucionet;
    @Autowired IlaciRepository ilacet;
    @Autowired BarnatorjaRepository barnatoret;

    private Ilaci ilaci(String emri) {
        return ilacet.findAll().stream().filter(i -> i.getEmri().equals(emri)).findFirst().orElseThrow();
    }

    private Vizita vizitaERe(Pacienti p, Mjeku m) {
        Institucioni i = institucionet.findAll().get(0);
        return kartela.regjistroVizite(new KerkesaVizite(p.getId(), m.getId(), i.getId(), "kontroll", ""));
    }

    private RezultatiKontrollit kontrollo(Pacienti p, Mjeku m, Vizita v, String... ilacet) {
        List<KerkesaRecete.Rresht> rreshtat = java.util.Arrays.stream(ilacet)
                .map(e -> new KerkesaRecete.Rresht(ilaci(e).getId(), "1x3", 10)).toList();
        return recete.kontrolloRecete(new KerkesaRecete(p.getId(), m.getId(), v.getId(), rreshtat));
    }

    @Test
    void alergjiaBllokonDhenienDerisaMjekuVendos() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        kartela.regjistroAlergjiOseVaksine(p.getId(),
                new KerkesaTeDhenash("ALERGJI", "Penicilina", "e larte", "skuqje", "aktive", null, null, null, null));
        Vizita v = vizitaERe(p, m);

        RezultatiKontrollit r = kontrollo(p, m, v, "Amoksicilin");
        assertTrue(r.kaRrezik());
        assertEquals("ALERGJI", r.paralajmerimet().get(0).getLloji());
        assertEquals(GjendjaRecetes.NE_PRITJE, r.receta().getGjendja());

        Long idRresht = r.receta().getRreshtat().get(0).getId();
        Long idParalajmerim = r.paralajmerimet().get(0).getId();
        Barnatorja b = barnatoret.findAll().get(0);

        assertThrows(IllegalStateException.class,
                () -> recete.regjistroDhenie(idRresht, b.getId(), 5, LocalDateTime.now(), null));
        assertThrows(IllegalArgumentException.class,
                () -> recete.regjistroVendim(idParalajmerim, Vendimi.VAZHDON, ""));

        Receta paVendimit = recete.regjistroVendim(idParalajmerim, Vendimi.VAZHDON, "benefiti eshte me i madh");
        assertEquals(GjendjaRecetes.E_LESHUAR, paVendimit.getGjendja());
        Receta pas1 = recete.regjistroDhenie(idRresht, b.getId(), 5, LocalDateTime.now(), null);
        assertEquals(GjendjaRecetes.E_DHENE_PJESERISHT, pas1.getGjendja());
        Receta pas2 = recete.regjistroDhenie(idRresht, b.getId(), 5, LocalDateTime.now(), null);
        assertEquals(GjendjaRecetes.E_DHENE_PLOTESISHT, pas2.getGjendja());
    }

    @Test
    void nderveprimiGjendetDheAnulimiEMbyllRecten() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);

        RezultatiKontrollit r = kontrollo(p, m, v, "Ibuprofen", "Aspirin");
        assertTrue(r.kaRrezik());
        assertEquals("NDERVEPRIM", r.paralajmerimet().get(0).getLloji());

        Receta pas = recete.regjistroVendim(r.paralajmerimet().get(0).getId(), Vendimi.ANULON, "");
        assertEquals(GjendjaRecetes.E_ANULUAR, pas.getGjendja());
        assertFalse(pas.eshteEVlefshme());
    }

    @Test
    void recetaPaRrezikNukKaParalajmerime() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        RezultatiKontrollit r = kontrollo(p, m, v, "Ibuprofen");
        assertFalse(r.kaRrezik());
        assertEquals(GjendjaRecetes.E_LESHUAR, r.receta().getGjendja());
    }

    @Test
    void recetaMbetetNePritjeDerisaTeVendosenTeGjithaParalajmerimet() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        kartela.regjistroAlergjiOseVaksine(p.getId(),
                new KerkesaTeDhenash("ALERGJI", "Penicilina", "e larte", "skuqje", "aktive", null, null, null, null));
        Vizita v = vizitaERe(p, m);
        RezultatiKontrollit r = kontrollo(p, m, v, "Amoksicilin", "Ibuprofen", "Aspirin");
        assertEquals(2, r.paralajmerimet().size());

        Receta pas1 = recete.regjistroVendim(r.paralajmerimet().get(0).getId(), Vendimi.VAZHDON, "arsye e pare");
        assertEquals(GjendjaRecetes.NE_PRITJE, pas1.getGjendja());
        Receta pas2 = recete.regjistroVendim(r.paralajmerimet().get(1).getId(), Vendimi.VAZHDON, "arsye e dyte");
        assertEquals(GjendjaRecetes.E_LESHUAR, pas2.getGjendja());
    }

    @Test
    void recetaNukBehetPerVizitTeMbyllur() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        kartela.mbyllVizite(v.getId(), m.getId());
        assertThrows(IllegalStateException.class, () -> kontrollo(p, m, v, "Ibuprofen"));
    }

    @Test
    void nderveprimiMeBarnatAktiveNgaRecetaEMeparshme() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        assertFalse(kontrollo(p, m, v, "Aspirin").kaRrezik());

        RezultatiKontrollit r = kontrollo(p, m, v, "Ibuprofen");
        assertTrue(r.kaRrezik());
        assertEquals("NDERVEPRIM", r.paralajmerimet().get(0).getLloji());
    }

    @Test
    void recetaEAnuluarNukLlogaritetSiBarneAktive() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        RezultatiKontrollit e = kontrollo(p, m, v, "Ibuprofen", "Aspirin");
        recete.regjistroVendim(e.paralajmerimet().get(0).getId(), Vendimi.ANULON, "");

        assertFalse(kontrollo(p, m, v, "Ibuprofen").kaRrezik());
    }

    @Test
    void ndryshimiIRecetesKontrollohetPerseri() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        RezultatiKontrollit r = kontrollo(p, m, v, "Ibuprofen", "Aspirin");
        Long idParalajmerim = r.paralajmerimet().get(0).getId();

        assertThrows(IllegalArgumentException.class,
                () -> recete.regjistroVendim(idParalajmerim, Vendimi.NDRYSHON, ""));

        // ndryshim qe ende ka rrezik: kontrolli i ri e kap perseri
        RezultatiKontrollit r2 = recete.ndryshoRecete(idParalajmerim, List.of(rresht("Ibuprofen"), rresht("Aspirin")));
        assertTrue(r2.kaRrezik());
        assertEquals(r.receta().getId(), r2.receta().getId());
        assertEquals(GjendjaRecetes.NE_PRITJE, r2.receta().getGjendja());

        // ndryshim pa rrezik: dhenia lejohet
        RezultatiKontrollit r3 = recete.ndryshoRecete(r2.paralajmerimet().get(0).getId(), List.of(rresht("Ibuprofen")));
        assertFalse(r3.kaRrezik());
        assertEquals(GjendjaRecetes.E_LESHUAR, r3.receta().getGjendja());
        Barnatorja b = barnatoret.findAll().get(0);
        Receta pas = recete.regjistroDhenie(r3.receta().getRreshtat().get(0).getId(), b.getId(), 5, LocalDateTime.now(), null);
        assertEquals(GjendjaRecetes.E_DHENE_PJESERISHT, pas.getGjendja());
    }

    private KerkesaRecete.Rresht rresht(String emri) {
        return new KerkesaRecete.Rresht(ilaci(emri).getId(), "1x3", 10);
    }

    @Test
    void historikuPerfshinRecetatEVizites() {
        Pacienti p = pacientet.findAll().get(0);
        Mjeku m = mjeket.findAll().get(0);
        Vizita v = vizitaERe(p, m);
        kontrollo(p, m, v, "Ibuprofen");
        var historiku = kartela.merrHistorikun(p.getId(),
                new com.ekartela.business.klinik.api.KontekstiKerkuesit(m.getId(), "test"));
        assertEquals(1, historiku.recetat().stream().filter(x -> x.idVizite().equals(v.getId())).count());
    }
}
