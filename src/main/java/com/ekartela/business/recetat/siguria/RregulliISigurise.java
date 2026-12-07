package com.ekartela.business.recetat.siguria;

import com.ekartela.business.klinik.api.KontekstKlinik;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import java.util.Optional;

// Strategy: cdo rregull sigurie e implementon kete ndërfaqe
public interface RregulliISigurise {

    Optional<ParalajmerimiRecetes> vlereso(Receta r, KontekstKlinik k);
}
