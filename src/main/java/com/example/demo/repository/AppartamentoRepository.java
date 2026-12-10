package com.example.demo.repository;

import com.example.demo.model.Appartamento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppartamentoRepository extends JpaRepository<Appartamento, Long> {

    @EntityGraph(attributePaths = "struttura")
    List<Appartamento> findAll();

    @EntityGraph(attributePaths = "struttura")
    List<Appartamento> findByStrutturaIdOrderByNumeroAsc(Long strutturaId);

    Optional<Appartamento> findByNumero(String numero);

    boolean existsByNumero(String numero);
}
