package com.example.demo.controller;

import com.example.demo.dto.AppartamentoDto;
import com.example.demo.service.AppartamentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/appartamenti")
public class AppartamentoController {

    private final AppartamentoService service;

    public AppartamentoController(AppartamentoService service) {
        this.service = service;
    }

    /** elenca gli appartamenti; con ?strutturaId= filtra per struttura. */
    @GetMapping
    public List<AppartamentoDto> elenco(@RequestParam(required = false) Long strutturaId) {
        return service.findAll(strutturaId);
    }

    /** legge un appartamento per id; 404 se non esiste. */
    @GetMapping("/{id}")
    public AppartamentoDto perId(@PathVariable Long id) {
        return service.findById(id);
    }

    /** CREA un appartamento collegato alla struttura indicata da strutturaId. */
    @PostMapping
    public ResponseEntity<AppartamentoDto> crea(@RequestBody AppartamentoDto dto) {
        AppartamentoDto creato = service.create(dto);
        return ResponseEntity.created(URI.create("/api/appartamenti/" + creato.id())).body(creato);
    }

    /** MODIFICA un appartamento esistente. */
    @PutMapping("/{id}")
    public AppartamentoDto aggiorna(@PathVariable Long id, @RequestBody AppartamentoDto dto) {
        return service.update(id, dto);
    }

    /** CANCELLA un appartamento. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> elimina(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
