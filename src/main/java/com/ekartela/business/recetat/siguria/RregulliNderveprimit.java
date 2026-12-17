package com.ekartela.business.recetat.siguria;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.recetat.model.NderveprimiBarnave;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import com.ekartela.data.recetat.NderveprimiBarnaveRepository;
import com.ekartela.data.recetat.ReceteRepository;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class RregulliNderveprimit implements RregulliISigurise {

    private final NderveprimiBarnaveRepository nderveprimet;
    private final ReceteRepository recetat;

    public RregulliNderveprimit(NderveprimiBarnaveRepository nderveprimet, ReceteRepository recetat) {
        this.nderveprimet = nderveprimet;
        this.recetat = recetat;
    }

    @Override
    public List<ParalajmerimiRecetes> vlereso(Receta r, KontekstKlinik k) {
        List<ParalajmerimiRecetes> gjetjet = new ArrayList<>();
        List<RreshtiIRecetes> rreshtat = r.getRreshtat();
        List<NderveprimiBarnave> tegjitha = nderveprimet.findAll();
        for (int i = 0; i < rreshtat.size(); i++) {
            for (int j = i + 1; j < rreshtat.size(); j++) {
                for (NderveprimiBarnave n : tegjitha) {
                    if (n.perfshin(rreshtat.get(i).getIlaci(), rreshtat.get(j).getIlaci())) {
                        String mesazhi = "Nderveprim mes " + rreshtat.get(i).getIlaci().getEmri()
                                + " dhe " + rreshtat.get(j).getIlaci().getEmri() + ": " + n.getPershkrimi() + rekomandimi(n);
                        gjetjet.add(ParalajmerimiFactory.ngaNderveprimi(r, n, mesazhi));
                    }
                }
            }
        }
        // barnat aktive: ilaçet nga recetat e tjera te pacientit qe jane ende te vlefshme (jo te anuluara, jo te skaduara)
        for (Receta tjeter : recetat.findByIdPacienti(r.getIdPacienti())) {
            if (Objects.equals(tjeter.getId(), r.getId()) || !tjeter.eshteEVlefshme() || tjeter.eshteESkaduar()) {
                continue;
            }
            for (RreshtiIRecetes aktiv : tjeter.getRreshtat()) {
                for (RreshtiIRecetes iRi : rreshtat) {
                    for (NderveprimiBarnave n : tegjitha) {
                        if (n.perfshin(iRi.getIlaci(), aktiv.getIlaci())) {
                            String mesazhi = "Nderveprim mes " + iRi.getIlaci().getEmri() + " dhe " + aktiv.getIlaci().getEmri()
                                    + " (barne aktive nga receta nr. " + tjeter.getId() + "): " + n.getPershkrimi() + rekomandimi(n);
                            gjetjet.add(ParalajmerimiFactory.ngaNderveprimi(r, n, mesazhi));
                        }
                    }
                }
            }
        }
        return gjetjet;
    }

    // shton rekomandimin ne mesazh kur rregulli e ka
    private static String rekomandimi(NderveprimiBarnave n) {
        return n.getRekomandimi() == null || n.getRekomandimi().isBlank() ? "" : "; rekomandimi: " + n.getRekomandimi();
    }
}
