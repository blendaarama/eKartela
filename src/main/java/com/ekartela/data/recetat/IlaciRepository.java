package com.ekartela.data.recetat;

import com.ekartela.business.recetat.model.Ilaci;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IlaciRepository extends JpaRepository<Ilaci, Long> {

    boolean existsByEmriIgnoreCase(String emri);
}
