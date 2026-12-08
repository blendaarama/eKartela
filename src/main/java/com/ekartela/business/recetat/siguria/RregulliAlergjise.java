package com.ekartela.business.recetat.siguria;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RregulliAlergjise implements RregulliISigurise {

    @Override
    public List<ParalajmerimiRecetes> vlereso(Receta r, KontekstKlinik k) {
        List<ParalajmerimiRecetes> gjetjet = new ArrayList<>();
        for (RreshtiIRecetes rreshti : r.getRreshtat()) {
            String substanca = rreshti.getIlaci().getSubstancaAktive();
            for (KontekstKlinik.AlergjiaPamje alergjia : k.alergjite()) {
                if (substanca != null && substanca.trim().equalsIgnoreCase(alergjia.substanca().trim())) {
                    String mesazhi = "Pacienti eshte alergjik ndaj " + alergjia.substanca()
                            + " (ilaci " + rreshti.getIlaci().getEmri() + ")";
                    gjetjet.add(ParalajmerimiFactory.ngaAlergjia(r, alergjia.id(), mesazhi));
                }
            }
        }
        return gjetjet;
    }
}
