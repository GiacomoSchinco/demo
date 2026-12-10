package com.example.demo.web;

import com.example.demo.dto.AppartamentoDto;
import com.example.demo.model.Appartamento;
import com.example.demo.model.Struttura;
import com.example.demo.repository.AppartamentoRepository;
import com.example.demo.repository.StrutturaRepository;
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
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/appartamenti")
public class AppartamentoController {

    private final AppartamentoRepository appartamenti;
    private final StrutturaRepository strutture;

    public AppartamentoController(AppartamentoRepository appartamenti,
                                  StrutturaRepository strutture) {
        this.appartamenti = appartamenti;
        this.strutture = strutture;
    }

    /** elenca gli appartamenti; con strutturaId filtra per struttura. */
    @GetMapping
    public List<AppartamentoDto> elenco(@RequestParam(required = false) Long strutturaId) {
        List<Appartamento> trovati = (strutturaId == null)
                ? appartamenti.findAll()
                : appartamenti.findByStrutturaIdOrderByNumeroAsc(strutturaId);
        return trovati.stream().map(AppartamentoDto::di).toList();
    }

    /** legge un appartamento per id; 404 se non esiste. */
    @GetMapping("/{id}")
    public AppartamentoDto perId(@PathVariable Long id) {
        return AppartamentoDto.di(cerca(id));
    }

    /** CREA un appartamento collegato alla struttura indicata da strutturaId. */
    @PostMapping
    public ResponseEntity<AppartamentoDto> crea(@RequestBody AppartamentoDto dto) {
        Struttura struttura = strutture.findById(dto.strutturaId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "struttura non trovata: " + dto.strutturaId()));
        if (appartamenti.existsByNumero(dto.numero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "numero già presente: " + dto.numero());
        }
        Appartamento a = dto.aEntita();
        a.setStruttura(struttura);
        Appartamento salvato = appartamenti.save(a);
        return ResponseEntity.created(URI.create("/api/appartamenti/" + salvato.getId()))
                .body(AppartamentoDto.di(salvato));
    }

    /** MODIFICA un appartamento esistente. */
    @PutMapping("/{id}")
    public AppartamentoDto aggiorna(@PathVariable Long id, @RequestBody AppartamentoDto dto) {
        Appartamento a = cerca(id);
        Struttura struttura = strutture.findById(dto.strutturaId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "struttura non trovata: " + dto.strutturaId()));
        a.setNumero(dto.numero());
        a.setPiano(dto.piano());
        a.setTipo(dto.tipo());
        a.setMetri(dto.metri());
        a.setServizi(dto.servizi());
        a.setPrezzo(dto.prezzo());
        a.setStruttura(struttura);
        return AppartamentoDto.di(appartamenti.save(a));
    }

    /** CANCELLA un appartamento. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> elimina(@PathVariable Long id) {
        appartamenti.delete(cerca(id));
        return ResponseEntity.noContent().build();
    }

    private Appartamento cerca(Long id) {
        return appartamenti.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "appartamento non trovato: " + id));
    }
}
