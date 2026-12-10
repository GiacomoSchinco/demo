package com.example.demo.controller;

import com.example.demo.dto.StrutturaRequest;
import com.example.demo.dto.StrutturaResponse;
import com.example.demo.service.StrutturaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Solo HTTP: riceve la richiesta, delega al service, costruisce la risposta.
 */
@RestController
@RequestMapping("/api/strutture")
public class StrutturaController {

    private final StrutturaService service;

    public StrutturaController(StrutturaService service) {
        this.service = service;
    }

    /** e) elenca tutte le strutture, includendo almeno ID e nome. */
    @GetMapping
    public List<StrutturaResponse> elenco() {
        return service.findAll();
    }

    /** b) elenca le strutture che hanno la fascia indicata (1..5). */
    @GetMapping("/fascia/{fascia}")
    public List<StrutturaResponse> perFascia(@PathVariable Integer fascia) {
        return service.findByFascia(fascia);
    }

    /** legge una struttura per id; 404 se non esiste. */
    @GetMapping("/{id}")
    public StrutturaResponse perId(@PathVariable Long id) {
        return service.findById(id);
    }

    /** CREA una struttura. */
    @PostMapping
    public ResponseEntity<StrutturaResponse> crea(@Valid @RequestBody StrutturaRequest request) {
        StrutturaResponse creata = service.create(request);
        return ResponseEntity.created(URI.create("/api/strutture/" + creata.id())).body(creata);
    }

    /** MODIFICA tutti i campi di una struttura esistente. */
    @PutMapping("/{id}")
    public StrutturaResponse aggiorna(@PathVariable Long id,
                                      @Valid @RequestBody StrutturaRequest request) {
        return service.update(id, request);
    }

    /** c) aggiorna solo la fascia della struttura identificata dal nome. */
    @PatchMapping("/nome/{nome}/fascia")
    public StrutturaResponse aggiornaFascia(@PathVariable String nome, @RequestParam Integer fascia) {
        return service.updateFasciaByNome(nome, fascia);
    }

    /** CANCELLA una struttura per id (con i suoi appartamenti). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> elimina(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /** d) cancella la struttura identificata dal nome. */
    @DeleteMapping("/nome/{nome}")
    public ResponseEntity<Void> eliminaPerNome(@PathVariable String nome) {
        service.deleteByNome(nome);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
