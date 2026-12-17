package com.ekartela.presentation.recetat;

import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.Dhenia;
import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import com.ekartela.business.recetat.model.Receta;
import com.ekartela.business.recetat.model.RreshtiIRecetes;
import com.ekartela.business.recetat.service.RezultatiKontrollit;
import java.time.LocalDateTime;
import java.util.List;

// pergjigjet e modulit Recetat: vetem ate qe i duhet klientit
public final class RecetatPamje {

    public record IlaciPamje(Long id, String emri, String substancaAktive, String kodiATC, String forma,
                             String fuqia) {
        static IlaciPamje nga(Ilaci i) {
            return new IlaciPamje(i.getId(), i.getEmri(), i.getSubstancaAktive(), i.getKodiATC(), i.getForma(),
                    i.getFuqia());
        }
    }

    private RecetatPamje() { }

    public record DheniePamje(String barnatorja, int sasia, LocalDateTime dataOra, String zevendesim) {
        static DheniePamje nga(Dhenia d) {
            return new DheniePamje(d.getBarnatorja().getEmri(), d.getSasia(), d.getDataOra(), d.getZevendesim());
        }
    }

    public record RreshtPamje(Long id, String ilaci, String doza, int sasia, int sasiaEMbetur,
                              String udhezimet, String kohezgjatja, List<DheniePamje> dhenijet) {
        static RreshtPamje nga(RreshtiIRecetes r) {
            return new RreshtPamje(r.getId(), r.getIlaci().getEmri(), r.getDoza(), r.getSasia(),
                    r.getSasiaEMbetur(), r.getUdhezimet(), r.getKohezgjatja(),
                    r.getDhenijet().stream().map(DheniePamje::nga).toList());
        }
    }

    public record RecetaPamje(Long id, Long idPacienti, Long idMjeku, Long idVizite,
                              LocalDateTime dataOra, LocalDateTime vlefshmeriaDeri, String gjendja,
                              int rimbushjetELejuara, List<RreshtPamje> rreshtat) {
        public static RecetaPamje nga(Receta r) {
            return new RecetaPamje(r.getId(), r.getIdPacienti(), r.getIdMjeku(), r.getIdVizite(),
                    r.getDataOra(), r.getVlefshmeriaDeri(), r.getGjendja().name(), r.getRimbushjetELejuara(),
                    r.getRreshtat().stream().map(RreshtPamje::nga).toList());
        }
    }

    public record ParalajmerimPamje(Long id, String lloji, String mesazhi, String vendimi,
                                    String arsyejaVazhdimit) {
        static ParalajmerimPamje nga(ParalajmerimiRecetes p) {
            return new ParalajmerimPamje(p.getId(), p.getLloji(), p.getMesazhi(),
                    p.getVendimi() == null ? null : p.getVendimi().name(), p.getArsyejaVazhdimit());
        }
    }

    public record RezultatiPamje(RecetaPamje receta, boolean kaRrezik, List<ParalajmerimPamje> paralajmerimet) {
        public static RezultatiPamje nga(RezultatiKontrollit r) {
            return new RezultatiPamje(RecetaPamje.nga(r.receta()), r.kaRrezik(),
                    r.paralajmerimet().stream().map(ParalajmerimPamje::nga).toList());
        }
    }
}
