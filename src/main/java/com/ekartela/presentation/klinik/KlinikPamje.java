package com.ekartela.presentation.klinik;

import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.klinik.model.Alergjia;
import com.ekartela.business.klinik.model.Diagnoza;
import com.ekartela.business.klinik.model.Korrigjimi;
import com.ekartela.business.klinik.model.Vaksina;
import com.ekartela.business.klinik.model.Vizita;
import com.ekartela.business.klinik.service.Historiku;
import com.ekartela.business.recetat.api.ReceteSummary;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// pergjigjet e modulit Klinik: vetem ate qe i duhet klientit
public final class KlinikPamje {

    private KlinikPamje() { }

    public record PacientiPamje(Long id, String numriPersonal, String emri, String mbiemri) {
        static PacientiPamje nga(Pacienti p) {
            return new PacientiPamje(p.getId(), p.getNumriPersonal(), p.getEmri(), p.getMbiemri());
        }
    }

    public record DiagnozaPamje(String kodiICD10, String pershkrimi, String statusi) {
        static DiagnozaPamje nga(Diagnoza d) {
            return new DiagnozaPamje(d.getKodiICD10(), d.getPershkrimi(), d.getStatusi());
        }
    }

    public record KorrigjimPamje(String mjeku, String arsyeja, String tekstiIRi, LocalDateTime dataOra) {
        static KorrigjimPamje nga(Korrigjimi k) {
            return new KorrigjimPamje(k.getMjeku().getEmri() + " " + k.getMjeku().getMbiemri(),
                    k.getArsyeja(), k.getTekstiIRi(), k.getDataOra());
        }
    }

    public record VizitaPamje(Long id, LocalDateTime dataOra, String arsyeja, String gjendja,
                              String shenimiKlinik, String pacienti, String mjeku, String institucioni,
                              List<DiagnozaPamje> diagnozat, List<KorrigjimPamje> korrigjimet) {
        public static VizitaPamje nga(Vizita v) {
            return new VizitaPamje(v.getId(), v.getDataOra(), v.getArsyeja(), v.getGjendja().name(),
                    v.getShenimiKlinik(),
                    v.getPacienti().getEmri() + " " + v.getPacienti().getMbiemri(),
                    v.getMjeku().getEmri() + " " + v.getMjeku().getMbiemri(),
                    v.getInstitucioni().getEmri(),
                    v.getDiagnozat().stream().map(DiagnozaPamje::nga).toList(),
                    v.getKorrigjimet().stream().map(KorrigjimPamje::nga).toList());
        }
    }

    public record AlergjiaPamje(Long id, String substanca, String ashpersia, String reaksioni, String statusi) {
        static AlergjiaPamje nga(Alergjia a) {
            return new AlergjiaPamje(a.getId(), a.getSubstanca(), a.getAshpersia(), a.getReaksioni(), a.getStatusi());
        }
    }

    public record VaksinaPamje(String lloji, LocalDate data, String doza, String numriISerise) {
        static VaksinaPamje nga(Vaksina v) {
            return new VaksinaPamje(v.getLloji(), v.getData(), v.getDoza(), v.getNumriISerise());
        }
    }

    public record HistorikuPamje(Long idPacienti, List<VizitaPamje> vizitat, List<AlergjiaPamje> alergjite,
                                 List<VaksinaPamje> vaksinat, List<ReceteSummary> recetat) {
        public static HistorikuPamje nga(Historiku h) {
            return new HistorikuPamje(h.idPacienti(),
                    h.vizitat().stream().map(VizitaPamje::nga).toList(),
                    h.alergjite().stream().map(AlergjiaPamje::nga).toList(),
                    h.vaksinat().stream().map(VaksinaPamje::nga).toList(),
                    h.recetat());
        }
    }
}
