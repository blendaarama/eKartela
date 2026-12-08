package com.ekartela.business.recetat.api;

import java.time.LocalDateTime;

public record ReceteSummary(Long idRecete, Long idVizite, String gjendja, LocalDateTime dataOra,
                            String vendimet) { }
