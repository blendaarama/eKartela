package com.ekartela.business.recetat.siguria;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class KontrolluesISigurise {

    // Spring i jep te gjitha rregullat qe implementojne RregulliISigurise
    private final List<RregulliISigurise> rregullat;

    public KontrolluesISigurise(List<RregulliISigurise> rregullat) {
        this.rregullat = rregullat;
    }

    public List<ParalajmerimiRecetes> kontrollo(Receta r, KontekstKlinik k) {
        if (r.getRreshtat().isEmpty()) {
            throw new IllegalArgumentException("Receta duhet te kete te pakten nje rresht.");
        }
        List<ParalajmerimiRecetes> paralajmerimet = new ArrayList<>();
        for (RregulliISigurise rregulli : rregullat) {
            Optional<ParalajmerimiRecetes> p = rregulli.vlereso(r, k);
            p.ifPresent(paralajmerimet::add);
        }
        return paralajmerimet;
    }
}
