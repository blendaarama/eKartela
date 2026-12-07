package com.ekartela.data.recetat;

import com.ekartela.business.recetat.model.ParalajmerimiRecetes;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParalajmerimiRecetesRepository extends JpaRepository<ParalajmerimiRecetes, Long> {

    List<ParalajmerimiRecetes> findByRecetaId(Long idRecete);
}
