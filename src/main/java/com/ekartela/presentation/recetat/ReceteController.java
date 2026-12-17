package com.ekartela.presentation.recetat;

import com.ekartela.presentation.recetat.RecetatPamje.IlaciPamje;
import com.ekartela.business.recetat.service.KerkesaRecete;
import com.ekartela.business.recetat.service.KontekstiFarmacistit;
import com.ekartela.business.recetat.service.ReceteService;
import com.ekartela.presentation.recetat.RecetatPamje.RecetaPamje;
import com.ekartela.presentation.recetat.RecetatPamje.RezultatiPamje;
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

    @GetMapping("/ilacet")
    public List<IlaciPamje> listoIlacet() {
        return receteService.listoIlacet().stream().map(IlaciPamje::nga).toList();
    }

    @PostMapping("/ilacet")
    public IlaciPamje regjistroIlac(@RequestBody IlaciDto dto) {
        return IlaciPamje.nga(receteService.regjistroIlac(dto.emri(), dto.substancaAktive(), dto.kodiATC(), dto.forma(), dto.fuqia()));
    }

    @PostMapping("/kontrollo")
    public RezultatiPamje kontrolloRecete(@RequestBody KerkesaReceteDto dto) {
        List<KerkesaRecete.Rresht> rreshtat = dto.rreshtat().stream()
                .map(r -> new KerkesaRecete.Rresht(r.idIlaci(), r.doza(), r.sasia(), r.udhezimet(), r.kohezgjatja())).toList();
        int rimbushjet = dto.rimbushjetELejuara() == null ? 0 : dto.rimbushjetELejuara();
        return RezultatiPamje.nga(receteService.kontrolloRecete(
                new KerkesaRecete(dto.idPacienti(), dto.idMjeku(), dto.idVizite(), rimbushjet, rreshtat)));
    }

    @PostMapping("/paralajmerimet/{idParalajmerimi}/vendim")
    public RecetaPamje regjistroVendim(@PathVariable Long idParalajmerimi, @RequestBody VendimiDto dto) {
        return RecetaPamje.nga(receteService.regjistroVendim(idParalajmerimi, dto.vendimi(), dto.arsyeja()));
    }

    @PostMapping("/paralajmerimet/{idParalajmerimi}/ndrysho")
    public RezultatiPamje ndryshoRecete(@PathVariable Long idParalajmerimi, @RequestBody NdryshimDto dto) {
        List<KerkesaRecete.Rresht> rreshtat = dto.rreshtat() == null ? List.of() : dto.rreshtat().stream()
                .map(r -> new KerkesaRecete.Rresht(r.idIlaci(), r.doza(), r.sasia(), r.udhezimet(), r.kohezgjatja())).toList();
        return RezultatiPamje.nga(receteService.ndryshoRecete(idParalajmerimi, rreshtat));
    }

    @PostMapping("/dhenie")
    public RecetaPamje regjistroDhenie(@RequestBody DhenieDto dto) {
        return RecetaPamje.nga(receteService.regjistroDhenie(dto.idRreshti(), dto.idBarnatore(), dto.sasia(), dto.dataOra(), dto.zevendesim()));
    }

    @GetMapping("/{idRecete}")
    public RecetaPamje shqyrtoRecete(@PathVariable Long idRecete, @RequestParam Long idBarnatore) {
        return RecetaPamje.nga(receteService.shqyrtoRecete(idRecete, new KontekstiFarmacistit(idBarnatore)));
    }
}
