package com.ekartela.data.klinik;

import com.ekartela.business.klinik.model.Mjeku;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MjekuRepository extends JpaRepository<Mjeku, Long> {
}
