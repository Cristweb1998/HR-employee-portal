package com.hrportal.repository;

import com.hrportal.entity.Dipendente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DipendenteRepository extends JpaRepository<Dipendente, Long> {
    Optional<Dipendente> findByEmailAndPassword(String email, String password);
}