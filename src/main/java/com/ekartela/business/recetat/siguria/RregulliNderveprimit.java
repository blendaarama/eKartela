package com.ekartela.business.recetat.siguria;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.recetat.model.NderveprimiBarnave;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import com.ekartela.data.recetat.NderveprimiBarnaveRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RregulliNderveprimit implements RregulliISigurise {

    private final NderveprimiBarnaveRepository nderveprimet;

    public RregulliNderveprimit(NderveprimiBarnaveRepository nderveprimet) {
        this.nderveprimet = nderveprimet;
    }

    @Override
    public Optional<ParalajmerimiRecetes> vlereso(Receta r, KontekstKlinik k) {
        List<RreshtiIRecetes> rreshtat = r.getRreshtat();
        List<NderveprimiBarnave> tegjitha = nderveprimet.findAll();
        for (int i = 0; i < rreshtat.size(); i++) {
            for (int j = i + 1; j < rreshtat.size(); j++) {
                for (NderveprimiBarnave n : tegjitha) {
                    if (n.perfshin(rreshtat.get(i).getIlaci(), rreshtat.get(j).getIlaci())) {
                        String mesazhi = "Nderveprim mes " + rreshtat.get(i).getIlaci().getEmri()
                                + " dhe " + rreshtat.get(j).getIlaci().getEmri() + ": " + n.getPershkrimi();
                        return Optional.of(ParalajmerimiFactory.ngaNderveprimi(r, n, mesazhi));
                    }
                }
            }
        }
        return Optional.empty();
    }
}
