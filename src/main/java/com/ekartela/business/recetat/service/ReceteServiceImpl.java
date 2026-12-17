package com.ekartela.business.recetat.service;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.klinik.api.KontekstKlinikApi;
import com.ekartela.business.klinik.api.KontekstiKerkuesit;
import com.ekartela.business.recetat.api.ReceteSummary;
import com.ekartela.business.recetat.api.ReceteSummaryApi;
import com.ekartela.business.recetat.model.Barnatorja;
import com.ekartela.business.recetat.model.Dhenia;
import com.ekartela.business.recetat.model.GjendjaRecetes;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import com.ekartela.business.recetat.model.Vendimi;
import com.ekartela.business.recetat.siguria.KontrolluesISigurise;
import com.ekartela.data.recetat.BarnatorjaRepository;
import com.ekartela.data.recetat.IlaciRepository;
import com.ekartela.data.recetat.ParalajmerimiRecetesRepository;
import com.ekartela.data.recetat.ReceteRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReceteServiceImpl implements ReceteService, ReceteSummaryApi {

    private final ReceteRepository receteRepository;
    private final IlaciRepository ilaciRepository;
    private final BarnatorjaRepository barnatorjaRepository;
    private final ParalajmerimiRecetesRepository paralajmerimiRepository;
    private final KontrolluesISigurise kontrolluesISigurise;
    private final KontekstKlinikApi kontekstKlinikApi;

    public ReceteServiceImpl(ReceteRepository receteRepository,
                             IlaciRepository ilaciRepository,
                             BarnatorjaRepository barnatorjaRepository,
                             ParalajmerimiRecetesRepository paralajmerimiRepository,
                             KontrolluesISigurise kontrolluesISigurise,
                             KontekstKlinikApi kontekstKlinikApi) {
        this.receteRepository = receteRepository;
        this.ilaciRepository = ilaciRepository;
        this.barnatorjaRepository = barnatorjaRepository;
        this.paralajmerimiRepository = paralajmerimiRepository;
        this.kontrolluesISigurise = kontrolluesISigurise;
        this.kontekstKlinikApi = kontekstKlinikApi;
    }

    @Override
    public Ilaci regjistroIlac(String emri, String substancaAktive, String kodiATC, String forma, String fuqia) {
        if (emri == null || emri.isBlank() || substancaAktive == null || substancaAktive.isBlank()) {
            throw new IllegalArgumentException("Emri dhe substanca aktive jane te detyrueshme.");
        }
        if (ilaciRepository.existsByEmriIgnoreCase(emri.trim())) {
            throw new IllegalStateException("Ilaci " + emri.trim() + " ekziston tashme.");
        }
        return ilaciRepository.save(new Ilaci(emri.trim(), substancaAktive.trim(), kodiATC, forma, fuqia));
    }

    @Override
    public List<Ilaci> listoIlacet() {
        return ilaciRepository.findAll();
    }

    // merr kontekstin nga moduli Klinik, krijon receten dhe e kontrollon me rregullat
    @Override
    public RezultatiKontrollit kontrolloRecete(KerkesaRecete k) {
        if (k.rreshtat() == null || k.rreshtat().isEmpty()) {
            throw new IllegalArgumentException("Receta duhet te kete te pakten nje rresht.");
        }
        KontekstKlinik konteksti = kontekstKlinikApi.merrKontekstinKlinik(
                k.idPacienti(), k.idVizite(), new KontekstiKerkuesit(k.idMjeku(), "kontroll i recetes"));
        if (!"NE_PROCES".equals(konteksti.gjendjaVizites().name())) {
            throw new IllegalStateException("Vizita nuk eshte aktive.");
        }

        Receta receta = new Receta(k.idPacienti(), k.idMjeku(), k.idVizite(), LocalDateTime.now(), k.rimbushjetELejuara());
        for (KerkesaRecete.Rresht rr : k.rreshtat()) {
            Ilaci ilaci = ilaciRepository.findById(rr.idIlaci())
                    .orElseThrow(() -> new NoSuchElementException("Ilaci nuk ekziston."));
            receta.shtoRresht(new RreshtiIRecetes(ilaci, rr.doza(), rr.sasia(), rr.udhezimet(), rr.kohezgjatja()));
        }
        receta = receteRepository.save(receta);

        List<ParalajmerimiRecetes> paralajmerimet = kontrolluesISigurise.kontrollo(receta, konteksti);
        if (!paralajmerimet.isEmpty()) {
            // me rrezik: receta pret vendimin e mjekut
            receta.vendosNePritje();
            receta = receteRepository.save(receta);
        }
        paralajmerimiRepository.saveAll(paralajmerimet);
        return new RezultatiKontrollit(receta, paralajmerimet);
    }

    // VAZHDON kerkon arsye, ANULON e anulon recetën; NDRYSHON behet me ndryshoRecete
    @Override
    public Receta regjistroVendim(Long idParalajmerimi, Vendimi vendimi, String arsyeja) {
        ParalajmerimiRecetes p = paralajmerimiRepository.findById(idParalajmerimi)
                .orElseThrow(() -> new NoSuchElementException("Paralajmerimi nuk ekziston."));
        if (vendimi == Vendimi.NDRYSHON) {
            throw new IllegalArgumentException("Per NDRYSHON dergo ilaçet e reja, qe receta te kontrollohet perseri.");
        }
        p.regjistroVendim(vendimi, arsyeja);
        Receta receta = p.getReceta();
        if (vendimi == Vendimi.ANULON) {
            receta.anulo();
        } else if (receta.getGjendja() == GjendjaRecetes.NE_PRITJE) {
            // VAZHDON: receta leshohet kur nuk mbetet asnje paralajmerim pa vendim
            boolean kaTePritura = paralajmerimiRepository.findByRecetaId(receta.getId()).stream()
                    .anyMatch(x -> x.getVendimi() == null);
            if (!kaTePritura) {
                receta.lesho();
            }
        }
        paralajmerimiRepository.save(p);
        return receteRepository.save(receta);
    }

    // NDRYSHON: zevendeson rreshtat, merr perseri kontekstin klinik dhe e kontrollon recetën perseri
    @Override
    public RezultatiKontrollit ndryshoRecete(Long idParalajmerimi, List<KerkesaRecete.Rresht> rreshtatERinj) {
        if (rreshtatERinj == null || rreshtatERinj.isEmpty()) {
            throw new IllegalArgumentException("Receta e ndryshuar duhet te kete te pakten nje rresht.");
        }
        ParalajmerimiRecetes p = paralajmerimiRepository.findById(idParalajmerimi)
                .orElseThrow(() -> new NoSuchElementException("Paralajmerimi nuk ekziston."));
        if (p.getVendimi() != null) {
            throw new IllegalStateException("Paralajmerimi ka vendim tashme.");
        }
        Receta receta = p.getReceta();
        KontekstKlinik konteksti = kontekstKlinikApi.merrKontekstinKlinik(receta.getIdPacienti(), receta.getIdVizite(),
                new KontekstiKerkuesit(receta.getIdMjeku(), "rikontroll i recetes"));
        if (!"NE_PROCES".equals(konteksti.gjendjaVizites().name())) {
            throw new IllegalStateException("Vizita nuk eshte aktive.");
        }
        // te gjitha paralajmerimet qe presin vendim zgjidhen me NDRYSHON
        List<ParalajmerimiRecetes> teVjetrat = paralajmerimiRepository.findByRecetaId(receta.getId());
        for (ParalajmerimiRecetes v : teVjetrat) {
            if (v.getVendimi() == null) {
                v.regjistroVendim(Vendimi.NDRYSHON, null);
            }
        }
        paralajmerimiRepository.saveAll(teVjetrat);
        List<RreshtiIRecetes> teRinj = new java.util.ArrayList<>();
        for (KerkesaRecete.Rresht rr : rreshtatERinj) {
            Ilaci ilaci = ilaciRepository.findById(rr.idIlaci())
                    .orElseThrow(() -> new NoSuchElementException("Ilaci nuk ekziston."));
            teRinj.add(new RreshtiIRecetes(ilaci, rr.doza(), rr.sasia(), rr.udhezimet(), rr.kohezgjatja()));
        }
        receta.zevendesoRreshtat(teRinj);
        receta = receteRepository.save(receta);
        List<ParalajmerimiRecetes> paralajmerimet = kontrolluesISigurise.kontrollo(receta, konteksti);
        if (paralajmerimet.isEmpty()) {
            receta.lesho();
        } else {
            receta.vendosNePritje();
        }
        receta = receteRepository.save(receta);
        paralajmerimiRepository.saveAll(paralajmerimet);
        return new RezultatiKontrollit(receta, paralajmerimet);
    }

    // nuk lejohet dhenie nese ka paralajmerim qe ende pret vendimin e mjekut
    // noRollbackFor: kur receta ka skaduar, gjendja E_PERFUNDUAR ruhet edhe pse dhenia refuzohet
    @Override
    @Transactional(noRollbackFor = IllegalStateException.class)
    public Receta regjistroDhenie(Long idRreshti, Long idBarnatore, int sasia, LocalDateTime dataOra, String zevendesim) {
        Receta receta = receteRepository.findByRreshtatId(idRreshti)
                .orElseThrow(() -> new NoSuchElementException("Rreshti nuk ekziston."));
        Barnatorja barnatorja = barnatorjaRepository.findById(idBarnatore)
                .orElseThrow(() -> new NoSuchElementException("Barnatorja nuk ekziston."));
        if (receta.getGjendja() == GjendjaRecetes.NE_PRITJE) {
            throw new IllegalStateException("Receta pret vendimin e mjekut.");
        }
        if (receta.getGjendja() == GjendjaRecetes.E_ANULUAR || !receta.eshteEVlefshme()) {
            throw new IllegalStateException("Receta nuk eshte e vlefshme per dhenie.");
        }
        if (receta.perfundoNeseKaSkaduar()) {
            receteRepository.save(receta);
            throw new IllegalStateException("Receta ka skaduar dhe tani eshte E_PERFUNDUAR.");
        }
        for (ParalajmerimiRecetes p : paralajmerimiRepository.findByRecetaId(receta.getId())) {
            if (p.getVendimi() == null) {
                throw new IllegalStateException("Receta ka paralajmerim pa vendim te mjekut.");
            }
        }
        RreshtiIRecetes rreshti = receta.getRreshtat().stream()
                .filter(r -> r.getId().equals(idRreshti)).findFirst().orElseThrow();
        rreshti.shtoDhenie(new Dhenia(barnatorja, sasia, dataOra, zevendesim));
        receta.perditesoGjendjenPasDhenies();
        return receteRepository.save(receta);
    }

    // farmacisti e sheh recetën; nese ka skaduar, shenohet E_PERFUNDUAR
    @Override
    public Receta shqyrtoRecete(Long idRecete, KontekstiFarmacistit kontekstiFarmacistit) {
        barnatorjaRepository.findById(kontekstiFarmacistit.idBarnatorja())
                .orElseThrow(() -> new NoSuchElementException("Farmacisti nuk eshte i autorizuar."));
        Receta receta = receteRepository.findById(idRecete)
                .orElseThrow(() -> new NoSuchElementException("Receta nuk ekziston."));
        if (receta.perfundoNeseKaSkaduar()) {
            receta = receteRepository.save(receta);
        }
        return receta;
    }

    // e perdor moduli Klinik per historikun; recetat e skaduara shenohen E_PERFUNDUAR
    @Override
    public List<ReceteSummary> merrPermbledhjeRecete(Long idVizite) {
        List<Receta> teVizites = receteRepository.findByIdVizite(idVizite);
        for (Receta r : teVizites) {
            if (r.perfundoNeseKaSkaduar()) {
                receteRepository.save(r);
            }
        }
        return teVizites.stream()
                .map(r -> new ReceteSummary(r.getId(), r.getIdVizite(), r.getGjendja().name(), r.getDataOra(),
                        vendimetEMjekut(r)))
                .toList();
    }

    // vendimet e mjekut per paralajmerimet e recetes, p.sh. "NDRYSHON"
    private String vendimetEMjekut(Receta r) {
        return paralajmerimiRepository.findByRecetaId(r.getId()).stream()
                .map(ParalajmerimiRecetes::getVendimi)
                .filter(v -> v != null)
                .map(Vendimi::name)
                .distinct()
                .collect(java.util.stream.Collectors.joining(", "));
    }
}
