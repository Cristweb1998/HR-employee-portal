package com.hrportal.repository;

import com.hrportal.entity.Timbratura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TimbraturaRepository extends JpaRepository<Timbratura, Long> {
    List<Timbratura> findByDipendenteIdOrderByDataLavoroDescOraEntrataDesc(Long dipendenteId);
}