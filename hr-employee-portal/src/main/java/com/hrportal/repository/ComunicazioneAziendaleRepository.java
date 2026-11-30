package com.hrportal.repository;

import com.hrportal.entity.ComunicazioneAziendale;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComunicazioneAziendaleRepository extends JpaRepository<ComunicazioneAziendale, Long> {
    List<ComunicazioneAziendale> findAllByOrderByDataPubblicazioneDesc();
}