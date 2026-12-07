package com.ekartela.data.klinik;

import com.ekartela.business.klinik.model.Vizita;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VizitaRepository extends JpaRepository<Vizita, Long> {

    // Për historikun e pacientit (merrHistorikun): vizitat më të reja së pari
    List<Vizita> findByPacientiIdOrderByDataOraDesc(Long idPacienti);
}
