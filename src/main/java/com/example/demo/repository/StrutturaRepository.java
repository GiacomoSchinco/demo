package com.example.demo.repository;

import com.example.demo.model.Struttura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StrutturaRepository extends JpaRepository<Struttura, Long> {

    Optional<Struttura> findByNome(String nome);

    boolean existsByNome(String nome);

    List<Struttura> findByLocalitaIgnoreCase(String localita);

    List<Struttura> findByFasciaOrderByNomeAsc(Integer fascia);
}
