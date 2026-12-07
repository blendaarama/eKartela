package com.ekartela.business.recetat.siguria;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RregulliAlergjise implements RregulliISigurise {

    @Override
    public Optional<ParalajmerimiRecetes> vlereso(Receta r, KontekstKlinik k) {
        for (RreshtiIRecetes rreshti : r.getRreshtat()) {
            String substanca = rreshti.getIlaci().getSubstancaAktive();
            for (KontekstKlinik.AlergjiaPamje alergjia : k.alergjite()) {
                if (substanca != null && substanca.equalsIgnoreCase(alergjia.substanca())) {
                    String mesazhi = "Pacienti eshte alergjik ndaj " + alergjia.substanca()
                            + " (ilaci " + rreshti.getIlaci().getEmri() + ")";
                    return Optional.of(ParalajmerimiFactory.ngaAlergjia(r, alergjia.id(), mesazhi));
                }
            }
        }
        return Optional.empty();
    }
}
