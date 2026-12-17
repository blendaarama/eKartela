package com.ekartela.config;

import com.ekartela.business.klinik.model.Institucioni;
import com.ekartela.business.klinik.model.Mjeku;
import com.ekartela.business.klinik.model.Pacienti;
import com.ekartela.business.recetat.model.Barnatorja;
import com.ekartela.business.recetat.model.Ilaci;
import com.ekartela.business.recetat.model.NderveprimiBarnave;
import com.ekartela.data.klinik.InstitucioniRepository;
import com.ekartela.data.klinik.MjekuRepository;
import com.ekartela.data.klinik.PacientiRepository;
import com.ekartela.data.recetat.BarnatorjaRepository;
import com.ekartela.data.recetat.IlaciRepository;
import com.ekartela.data.recetat.NderveprimiBarnaveRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// te dhena testuese qe te mund ta provojme sistemin
@Configuration
public class TeDhenatFillestare {

    @Bean
    CommandLineRunner ngarkoTeDhenat(PacientiRepository pacientet, MjekuRepository mjeket,
                                     InstitucioniRepository institucionet, IlaciRepository ilacet,
                                     BarnatorjaRepository barnatoret,
                                     NderveprimiBarnaveRepository nderveprimet) {
        return args -> {
            if (pacientet.count() > 0) {
                return;
            }
            pacientet.save(new Pacienti("1000000001", "Pacient", "Test", LocalDate.of(1990, 1, 1), "F", "044000000"));
            mjeket.save(new Mjeku("LIC-001", "Mjek", "Test", "Mjekesi e pergjithshme"));
            institucionet.save(new Institucioni("Institucion Test", "Qender shendetesore", "Prishtine"));

            Ilaci amoksicilin = ilacet.save(new Ilaci("Amoksicilin", "Penicilina", "J01CA04", "kapsula", "500 mg"));
            Ilaci ibuprofen = ilacet.save(new Ilaci("Ibuprofen", "Ibuprofen", "M01AE01", "tableta", "400 mg"));
            Ilaci aspirin = ilacet.save(new Ilaci("Aspirin", "Acid acetilsalicilik", "N02BA01", "tableta", "500 mg"));
            barnatoret.save(new Barnatorja("Barnatore Test", "Prishtine"));
            nderveprimet.save(new NderveprimiBarnave(ibuprofen, aspirin, "mesatare",
                    "rrezik per gjakderdhje te stomakut",
                    "shmangni perdorimin e njekohshem ose konsultohuni me mjekun",
                    "te dhena demonstruese"));
        };
    }
}
