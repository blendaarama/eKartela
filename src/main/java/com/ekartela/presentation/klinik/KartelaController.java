package com.ekartela.presentation.klinik;

import com.ekartela.business.klinik.service.StatistikaKlinike;
import java.util.List;
import com.ekartela.presentation.klinik.KlinikPamje.PacientiPamje;
import com.ekartela.business.klinik.api.KontekstiKerkuesit;
import com.ekartela.business.klinik.service.KartelaService;
import com.ekartela.presentation.klinik.KlinikPamje.HistorikuPamje;
import com.ekartela.presentation.klinik.KlinikPamje.VizitaPamje;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/klinik")
public class KartelaController {

    private final KartelaService kartelaService;

    public KartelaController(KartelaService kartelaService) {
        this.kartelaService = kartelaService;
    }

    @GetMapping("/pacientet")
    public List<PacientiPamje> listoPacientet() {
        return kartelaService.listoPacientet().stream().map(PacientiPamje::nga).toList();
    }

    @PostMapping("/pacientet")
    public PacientiPamje regjistroPacient(@RequestBody PacientiDto dto) {
        return PacientiPamje.nga(kartelaService.regjistroPacient(dto.neKerkese()));
    }

    @GetMapping("/pacientet/{idPacienti}/kartela")
    public HistorikuPamje kartelaEPacientit(@PathVariable Long idPacienti) {
        return HistorikuPamje.nga(kartelaService.merrKartelenEPacientit(idPacienti));
    }

    @GetMapping("/statistika")
    public StatistikaKlinike statistika() {
        return kartelaService.statistikaKlinike();
    }

    @PostMapping("/vizitat")
    public VizitaPamje regjistroVizite(@RequestBody VizitaDto dto) {
        return VizitaPamje.nga(kartelaService.regjistroVizite(dto.neKerkese()));
    }

    @PostMapping("/vizitat/{idVizite}/diagnozat")
    public VizitaPamje regjistroDiagnoze(@PathVariable Long idVizite, @RequestBody DiagnozaDto dto) {
        return VizitaPamje.nga(kartelaService.regjistroDiagnoze(idVizite, dto.neKerkese()));
    }

    @PostMapping("/pacientet/{idPacienti}/te-dhena")
    public void regjistroAlergjiOseVaksine(@PathVariable Long idPacienti, @RequestBody TeDhenatDto dto) {
        kartelaService.regjistroAlergjiOseVaksine(idPacienti, dto.neKerkese());
    }

    @PostMapping("/vizitat/{idVizite}/mbyll")
    public VizitaPamje mbyllVizite(@PathVariable Long idVizite, @RequestParam Long idMjeku) {
        return VizitaPamje.nga(kartelaService.mbyllVizite(idVizite, idMjeku));
    }

    @PostMapping("/vizitat/{idVizite}/korrigjime")
    public VizitaPamje shtoKorrigjim(@PathVariable Long idVizite, @RequestParam Long idMjeku,
                                     @RequestBody KorrigjimDto dto) {
        return VizitaPamje.nga(kartelaService.shtoKorrigjim(idVizite, idMjeku, dto.arsyeja(), dto.tekstiIRi()));
    }

    @GetMapping("/pacientet/{idPacienti}/historiku")
    public HistorikuPamje merrHistorikun(@PathVariable Long idPacienti, @RequestParam Long idMjeku,
                                         @RequestParam String arsyeja) {
        return HistorikuPamje.nga(kartelaService.merrHistorikun(idPacienti, new KontekstiKerkuesit(idMjeku, arsyeja)));
    }
}
