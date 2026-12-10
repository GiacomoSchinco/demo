package com.example.demo.controller;

import com.example.demo.dto.AppartamentoDto;
import com.example.demo.dto.StrutturaDto;
import com.example.demo.service.StrutturaService;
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

    /** e) elenca tutte le strutture; con ?localita= filtra per città. */
    @GetMapping
    public List<StrutturaDto> elenco(@RequestParam(required = false) String localita) {
        return service.findAll(localita);
    }

    /** b) elenca le strutture che hanno la fascia indicata (1..5). */
    @GetMapping("/fascia/{fascia}")
    public List<StrutturaDto> perFascia(@PathVariable Integer fascia) {
        return service.findByFascia(fascia);
    }

    /** legge una struttura per id; 404 se non esiste. */
    @GetMapping("/{id}")
    public StrutturaDto perId(@PathVariable Long id) {
        return service.findById(id);
    }

    /** elenca gli appartamenti della struttura (consultazione in Angular). */
    @GetMapping("/{id}/appartamenti")
    public List<AppartamentoDto> appartamentiDellaStruttura(@PathVariable Long id) {
        return service.findAppartamenti(id);
    }

    /** CREA una struttura. */
    @PostMapping
    public ResponseEntity<StrutturaDto> crea(@RequestBody StrutturaDto dto) {
        StrutturaDto creata = service.create(dto);
        return ResponseEntity.created(URI.create("/api/strutture/" + creata.id())).body(creata);
    }

    /** MODIFICA tutti i campi di una struttura esistente. */
    @PutMapping("/{id}")
    public StrutturaDto aggiorna(@PathVariable Long id, @RequestBody StrutturaDto dto) {
        return service.update(id, dto);
    }

    /** c) aggiorna solo la fascia della struttura identificata dal nome. */
    @PatchMapping("/nome/{nome}/fascia")
    public StrutturaDto aggiornaFascia(@PathVariable String nome, @RequestParam Integer fascia) {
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
