package com.ekartela.business.recetat.service;

import com.ekartela.business.recetat.api.ReceteSummary;
import com.ekartela.business.recetat.api.ReceteSummaryApi;
import java.util.List;
import org.springframework.stereotype.Service;

// perkohesisht kthen liste bosh, e plotesojme me vone
@Service
public class ReceteServiceImpl implements ReceteSummaryApi {

    @Override
    public List<ReceteSummary> merrPermbledhjeRecete(Long idVizite) {
        return List.of();
    }
}
