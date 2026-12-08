package com.ekartela.business.klinik.service;

import com.ekartela.business.klinik.model.GjendjaVizites;
import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.klinik.api.KontekstKlinikApi;
import com.ekartela.business.klinik.api.KontekstiKerkuesit;
import com.ekartela.business.klinik.model.Alergjia;
import com.ekartela.business.klinik.model.Diagnoza;
import com.ekartela.business.klinik.model.Institucioni;
import com.ekartela.business.klinik.model.Korrigjimi;
import com.ekartela.business.klinik.model.Mjeku;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.model.ShenimiIQasjes;
import com.ekartela.business.klinik.model.Vaksina;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.business.recetat.api.ReceteSummary;
import com.ekartela.business.recetat.api.ReceteSummaryApi;
import com.ekartela.data.klinik.InstitucioniRepository;
import com.ekartela.data.klinik.MjekuRepository;
import com.ekartela.data.klinik.PacientiRepository;
import com.ekartela.data.klinik.ShenimiIQasjesRepository;
import com.ekartela.data.klinik.VizitaRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class KartelaServiceImpl implements KartelaService, KontekstKlinikApi {

    private final PacientiRepository pacientiRepository;
    private final VizitaRepository vizitaRepository;
    private final ShenimiIQasjesRepository shenimiIQasjesRepository;
    private final MjekuRepository mjekuRepository;
    private final InstitucioniRepository institucioniRepository;
    private final ReceteSummaryApi receteSummaryApi;

    public KartelaServiceImpl(PacientiRepository pacientiRepository,
                              VizitaRepository vizitaRepository,
                              ShenimiIQasjesRepository shenimiIQasjesRepository,
                              MjekuRepository mjekuRepository,
                              InstitucioniRepository institucioniRepository,
                              @Lazy ReceteSummaryApi receteSummaryApi) {
        this.pacientiRepository = pacientiRepository;
        this.vizitaRepository = vizitaRepository;
        this.shenimiIQasjesRepository = shenimiIQasjesRepository;
        this.mjekuRepository = mjekuRepository;
        this.institucioniRepository = institucioniRepository;
        this.receteSummaryApi = receteSummaryApi;
    }

        // kontrollon qe pacienti, mjeku dhe institucioni ekzistojne
    @Override
    public Pacienti regjistroPacient(KerkesaPacienti kerkesa) {
        if (kerkesa.emri() == null || kerkesa.emri().isBlank() || kerkesa.mbiemri() == null || kerkesa.mbiemri().isBlank()) {
            throw new IllegalArgumentException("Emri dhe mbiemri i pacientit jane te detyrueshem.");
        }
        if (kerkesa.numriPersonal() == null || kerkesa.numriPersonal().isBlank()) {
            throw new IllegalArgumentException("Numri personal eshte i detyrueshem.");
        }
        if (pacientiRepository.existsByNumriPersonal(kerkesa.numriPersonal().trim())) {
            throw new IllegalStateException("Ekziston pacient me kete numer personal.");
        }
        return pacientiRepository.save(new Pacienti(kerkesa.numriPersonal().trim(), kerkesa.emri().trim(),
                kerkesa.mbiemri().trim(), kerkesa.dataLindjes(), kerkesa.gjinia(), kerkesa.telefoni()));
    }

    @Override
    public List<Pacienti> listoPacientet() {
        return pacientiRepository.findAll();
    }

    @Override
    public Vizita regjistroVizite(KerkesaVizite kerkesa) {
        Pacienti pacienti = gjejPacientin(kerkesa.idPacienti());
        Mjeku mjeku = gjejMjekun(kerkesa.idMjeku());
        Institucioni institucioni = institucioniRepository.findById(kerkesa.idInstitucioni())
                .orElseThrow(() -> new NoSuchElementException("Institucioni nuk ekziston."));
        if (kerkesa.arsyeja() == null || kerkesa.arsyeja().isBlank()) {
            throw new IllegalArgumentException("Arsyeja e vizitës është e detyrueshme.");
        }
        Vizita vizita = new Vizita(pacienti, mjeku, institucioni, kerkesa.arsyeja(), kerkesa.shenimiKlinik());
        return vizitaRepository.save(vizita);
    }

        @Override
    public Vizita regjistroDiagnoze(Long idVizite, KerkesaDiagnoze kerkesa) {
        Vizita vizita = gjejVizite(idVizite);
        vizita.shtoDiagnoze(new Diagnoza(kerkesa.kodiICD10(), kerkesa.pershkrimi(), kerkesa.statusi(),
                java.time.LocalDate.now()));
        return vizitaRepository.save(vizita);
    }

        @Override
    public void regjistroAlergjiOseVaksine(Long idPacienti, KerkesaTeDhenash t) {
        Pacienti pacienti = gjejPacientin(idPacienti);
        if ("ALERGJI".equalsIgnoreCase(t.lloji())) {
            if (t.substanca() == null || t.substanca().isBlank()) {
                throw new IllegalArgumentException("Substanca e alergjisë është e detyrueshme.");
            }
            pacienti.shtoAlergji(new Alergjia(t.substanca().trim(), t.ashpersia(), t.reaksioni(), t.statusi()));
        } else if ("VAKSINE".equalsIgnoreCase(t.lloji())) {
            if (t.llojiVaksines() == null || t.llojiVaksines().isBlank()) {
                throw new IllegalArgumentException("Lloji i vaksinës është i detyrueshëm.");
            }
            pacienti.shtoVaksine(new Vaksina(t.llojiVaksines(), t.data(), t.doza(), t.numriISerise()));
        } else {
            throw new IllegalArgumentException("Lloji duhet të jetë ALERGJI ose VAKSINE.");
        }
        pacientiRepository.save(pacienti);
    }

        // vetem mjeku i vizites mund ta mbyllet
    @Override
    public Vizita mbyllVizite(Long idVizite, Long idMjeku) {
        Vizita vizita = gjejVizite(idVizite);
        kontrolloAutorizimin(vizita, idMjeku);
        vizita.mbyll();
        return vizitaRepository.save(vizita);
    }

        @Override
    public Vizita shtoKorrigjim(Long idVizite, Long idMjeku, String arsyeja, String tekstiIRi) {
        Vizita vizita = gjejVizite(idVizite);
        kontrolloAutorizimin(vizita, idMjeku);
        vizita.shtoKorrigjim(new Korrigjimi(vizita.getMjeku(), arsyeja, tekstiIRi));
        return vizitaRepository.save(vizita);
    }

        // kthen historikun dhe ruan qasjen
    @Override
    public Historiku merrHistorikun(Long idPacienti, KontekstiKerkuesit kerkuesi) {
        Pacienti pacienti = gjejPacientin(idPacienti);
        Mjeku mjeku = gjejMjekun(kerkuesi.idMjeku());

        List<Vizita> vizitat = vizitaRepository.findByPacientiIdOrderByDataOraDesc(idPacienti);
        List<ReceteSummary> recetat = new ArrayList<>();
        for (Vizita v : vizitat) {
            recetat.addAll(receteSummaryApi.merrPermbledhjeRecete(v.getId()));
        }
        regjistroQasjen(pacienti, mjeku, "MERR_HISTORIKUN", kerkuesi.arsyeja());
        return new Historiku(idPacienti, vizitat, pacienti.getAlergjite(), pacienti.getVaksinat(), recetat);
    }

    // pacienti e sheh vetem kartelen e vet, pa shenim qasjeje te mjekut
    @Override
    public Historiku merrKartelenEPacientit(Long idPacienti) {
        Pacienti pacienti = gjejPacientin(idPacienti);
        List<Vizita> vizitat = vizitaRepository.findByPacientiIdOrderByDataOraDesc(idPacienti);
        List<ReceteSummary> recetat = new ArrayList<>();
        for (Vizita v : vizitat) {
            recetat.addAll(receteSummaryApi.merrPermbledhjeRecete(v.getId()));
        }
        return new Historiku(idPacienti, vizitat, pacienti.getAlergjite(), pacienti.getVaksinat(), recetat);
    }

    @Override
    public StatistikaKlinike statistikaKlinike() {
        return new StatistikaKlinike(pacientiRepository.count(), vizitaRepository.count(),
                vizitaRepository.countByGjendja(GjendjaVizites.E_MBYLLUR));
    }

        // e perdor moduli i Recetave
    @Override
    public KontekstKlinik merrKontekstinKlinik(Long idPacienti, Long idVizite, KontekstiKerkuesit kerkuesi) {
        Pacienti pacienti = gjejPacientin(idPacienti);
        Vizita vizita = gjejVizite(idVizite);
        Mjeku mjeku = gjejMjekun(kerkuesi.idMjeku());
        if (!vizita.getPacienti().getId().equals(pacienti.getId())) {
            throw new IllegalArgumentException("Vizita nuk i përket këtij pacienti.");
        }
        List<String> diagnozat = vizita.getDiagnozat().stream()
                .map(d -> d.getKodiICD10() + " - " + d.getPershkrimi()).toList();
        List<KontekstKlinik.AlergjiaPamje> alergjite = pacienti.getAlergjite().stream()
                .map(a -> new KontekstKlinik.AlergjiaPamje(a.getId(), a.getSubstanca(), a.getAshpersia()))
                .toList();
        regjistroQasjen(pacienti, mjeku, "MERR_KONTEKSTIN_KLINIK", kerkuesi.arsyeja());
        return new KontekstKlinik(idPacienti, idVizite, vizita.getGjendja(), diagnozat, alergjite);
    }

    private void regjistroQasjen(Pacienti pacienti, Mjeku mjeku, String veprimi, String arsyeja) {
        shenimiIQasjesRepository.save(new ShenimiIQasjes(pacienti, mjeku, veprimi, arsyeja));
    }

    private void kontrolloAutorizimin(Vizita vizita, Long idMjeku) {
        if (!vizita.getMjeku().getId().equals(idMjeku)) {
            throw new SecurityException("Mjeku nuk është i autorizuar për këtë vizitë.");
        }
    }

    private Pacienti gjejPacientin(Long id) {
        return pacientiRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Pacienti nuk ekziston."));
    }

    private Mjeku gjejMjekun(Long id) {
        return mjekuRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Mjeku nuk ekziston."));
    }

    private Vizita gjejVizite(Long id) {
        return vizitaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Vizita nuk ekziston."));
    }
}
