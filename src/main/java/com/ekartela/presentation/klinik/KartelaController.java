package com.ekartela.presentation.klinik;

import com.ekartela.business.klinik.api.KontekstiKerkuesit;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.business.klinik.service.Historiku;
import com.ekartela.business.klinik.service.KartelaService;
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

    @PostMapping("/vizitat")
    public Vizita regjistroVizite(@RequestBody VizitaDto dto) {
        return kartelaService.regjistroVizite(dto);
    }

    @PostMapping("/vizitat/{idVizite}/diagnozat")
    public Vizita regjistroDiagnoze(@PathVariable Long idVizite, @RequestBody DiagnozaDto dto) {
        return kartelaService.regjistroDiagnoze(idVizite, dto);
    }

    @PostMapping("/pacientet/{idPacienti}/te-dhena")
    public void regjistroAlergjiOseVaksine(@PathVariable Long idPacienti, @RequestBody TeDhenatDto dto) {
        kartelaService.regjistroAlergjiOseVaksine(idPacienti, dto);
    }

    @PostMapping("/vizitat/{idVizite}/mbyll")
    public Vizita mbyllVizite(@PathVariable Long idVizite, @RequestParam Long idMjeku) {
        return kartelaService.mbyllVizite(idVizite, idMjeku);
    }

    @PostMapping("/vizitat/{idVizite}/korrigjime")
    public Vizita shtoKorrigjim(@PathVariable Long idVizite, @RequestParam Long idMjeku,
                                @RequestBody KorrigjimDto dto) {
        return kartelaService.shtoKorrigjim(idVizite, idMjeku, dto.arsyeja(), dto.tekstiIRi());
    }

    @GetMapping("/pacientet/{idPacienti}/historiku")
    public Historiku merrHistorikun(@PathVariable Long idPacienti, @RequestParam Long idMjeku,
                                    @RequestParam String arsyeja) {
        return kartelaService.merrHistorikun(idPacienti, new KontekstiKerkuesit(idMjeku, arsyeja));
    }
}
