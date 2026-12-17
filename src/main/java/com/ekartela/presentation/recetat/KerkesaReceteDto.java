package com.ekartela.presentation.recetat;

import java.util.List;

public record KerkesaReceteDto(Long idPacienti, Long idMjeku, Long idVizite, Integer rimbushjetELejuara,
                               List<RreshtDto> rreshtat) {

    public record RreshtDto(Long idIlaci, String doza, int sasia, String udhezimet, String kohezgjatja) { }
}
