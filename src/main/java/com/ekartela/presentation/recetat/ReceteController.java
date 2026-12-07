package com.ekartela.presentation.recetat;

import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.service.KerkesaRecete;
import com.ekartela.business.recetat.service.KontekstiFarmacistit;
import com.ekartela.business.recetat.service.ReceteService;
import com.ekartela.business.recetat.service.RezultatiKontrollit;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recetat")
public class ReceteController {

    private final ReceteService receteService;

    public ReceteController(ReceteService receteService) {
        this.receteService = receteService;
    }

    @PostMapping("/kontrollo")
    public RezultatiKontrollit kontrolloRecete(@RequestBody KerkesaReceteDto dto) {
        List<KerkesaRecete.Rresht> rreshtat = dto.rreshtat().stream()
                .map(r -> new KerkesaRecete.Rresht(r.idIlaci(), r.doza(), r.sasia())).toList();
        return receteService.kontrolloRecete(
                new KerkesaRecete(dto.idPacienti(), dto.idMjeku(), dto.idVizite(), rreshtat));
    }

    @PostMapping("/paralajmerimet/{idParalajmerimi}/vendim")
    public Receta regjistroVendim(@PathVariable Long idParalajmerimi, @RequestBody VendimiDto dto) {
        return receteService.regjistroVendim(idParalajmerimi, dto.vendimi(), dto.arsyeja());
    }

    @PostMapping("/dhenie")
    public Receta regjistroDhenie(@RequestBody DhenieDto dto) {
        return receteService.regjistroDhenie(dto.idRreshti(), dto.idBarnatore(), dto.sasia(), dto.dataOra());
    }

    @GetMapping("/{idRecete}")
    public Receta shqyrtoRecete(@PathVariable Long idRecete, @RequestParam Long idBarnatore) {
        return receteService.shqyrtoRecete(idRecete, new KontekstiFarmacistit(idBarnatore));
    }
}
