package com.ekartela.business.recetat.siguria;

import com.ekartela.business.recetat.model.NderveprimiBarnave;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;

// Factory: krijon paralajmerimin e duhur, rregullat nuk e dine si ndertohet
public final class ParalajmerimiFactory {

    private ParalajmerimiFactory() { }

    public static ParalajmerimiRecetes ngaAlergjia(Receta r, Long idAlergjia, String mesazhi) {
        return new ParalajmerimiRecetes(r, "ALERGJI", idAlergjia, null, mesazhi);
    }

    public static ParalajmerimiRecetes ngaNderveprimi(Receta r, NderveprimiBarnave n, String mesazhi) {
        return new ParalajmerimiRecetes(r, "NDERVEPRIM", null, n, mesazhi);
    }
}
