package com.ekartela.business.recetat.service;

import java.util.List;

public record KerkesaRecete(Long idPacienti, Long idMjeku, Long idVizite, int rimbushjetELejuara,
                            List<Rresht> rreshtat) {

    // pa rimbushje
    public KerkesaRecete(Long idPacienti, Long idMjeku, Long idVizite, List<Rresht> rreshtat) {
        this(idPacienti, idMjeku, idVizite, 0, rreshtat);
    }

    public record Rresht(Long idIlaci, String doza, int sasia, String udhezimet, String kohezgjatja) {

        public Rresht(Long idIlaci, String doza, int sasia) {
            this(idIlaci, doza, sasia, null, null);
        }
    }
}
