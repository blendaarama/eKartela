package com.ekartela.business.klinik.service;

import com.ekartela.business.klinik.model.Alergjia;
import com.ekartela.business.klinik.model.Vaksina;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.business.recetat.api.ReceteSummary;
import java.util.List;

public record Historiku(Long idPacienti, List<Vizita> vizitat, List<Alergjia> alergjite,
                        List<Vaksina> vaksinat, List<ReceteSummary> recetat) { }
