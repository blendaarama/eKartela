package com.ekartela.data.recetat;

import com.ekartela.business.recetat.model.Receta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceteRepository extends JpaRepository<Receta, Long> {

    List<Receta> findByIdVizite(Long idVizite);

    // recetat e pacientit, per barnat aktive
    List<Receta> findByIdPacienti(Long idPacienti);

    // receta qe e permban nje rresht te caktuar
    Optional<Receta> findByRreshtatId(Long idRreshti);
}
