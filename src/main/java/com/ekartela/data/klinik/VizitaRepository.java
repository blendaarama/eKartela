package com.ekartela.data.klinik;

import com.ekartela.business.klinik.model.GjendjaVizites;
import com.ekartela.business.klinik.model.Vizita;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VizitaRepository extends JpaRepository<Vizita, Long> {

    List<Vizita> findByPacientiIdOrderByDataOraDesc(Long idPacienti);

    long countByGjendja(GjendjaVizites gjendja);
}
