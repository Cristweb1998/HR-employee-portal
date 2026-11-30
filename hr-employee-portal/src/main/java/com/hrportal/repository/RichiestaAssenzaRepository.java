package com.hrportal.repository;

import com.hrportal.entity.RichiestaAssenza;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RichiestaAssenzaRepository extends JpaRepository<RichiestaAssenza, Long> {
    List<RichiestaAssenza> findByDipendenteIdOrderByDataRichiestaDesc(Long dipendenteId);
    List<RichiestaAssenza> findAllByOrderByDataRichiestaDesc();
}