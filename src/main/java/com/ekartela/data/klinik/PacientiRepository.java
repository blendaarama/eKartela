package com.ekartela.data.klinik;

import com.ekartela.business.klinik.model.Pacienti;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacientiRepository extends JpaRepository<Pacienti, Long> {

    boolean existsByNumriPersonal(String numriPersonal);
}
