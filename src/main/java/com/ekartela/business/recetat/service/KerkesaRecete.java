package com.ekartela.business.recetat.service;

import java.util.List;

public record KerkesaRecete(Long idPacienti, Long idMjeku, Long idVizite, List<Rresht> rreshtat) {

    public record Rresht(Long idIlaci, String doza, int sasia) { }
}
