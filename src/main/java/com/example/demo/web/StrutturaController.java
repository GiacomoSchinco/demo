package com.example.demo.web;

import com.example.demo.dto.AppartamentoDto;
import com.example.demo.dto.StrutturaDto;
import com.example.demo.model.Struttura;
import com.example.demo.repository.AppartamentoRepository;
import com.example.demo.repository.StrutturaRepository;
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
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/strutture")
public class StrutturaController {

    private final StrutturaRepository strutture;
    private final AppartamentoRepository appartamenti;

    public StrutturaController(StrutturaRepository strutture,
                               AppartamentoRepository appartamenti) {
        this.strutture = strutture;
        this.appartamenti = appartamenti;
    }

    /** e) elenca tutte le strutture (id e nome); con localita filtra per città. */
    @GetMapping
    public List<StrutturaDto> elenco(@RequestParam(required = false) String localita) {
        List<Struttura> trovate = (localita == null || localita.isBlank())
                ? strutture.findAll()
                : strutture.findByLocalitaIgnoreCase(localita);
        return trovate.stream().map(StrutturaDto::di).toList();
    }

    /** b) elenca le strutture che hanno la fascia indicata (1..5). */
    @GetMapping("/fascia/{fascia}")
    public List<StrutturaDto> perFascia(@PathVariable Integer fascia) {
        return strutture.findByFasciaOrderByNomeAsc(fascia).stream()
                .map(StrutturaDto::di)
                .toList();
    }

    /** legge una struttura per id; 404 se non esiste. */
    @GetMapping("/{id}")
    public StrutturaDto perId(@PathVariable Long id) {
        return StrutturaDto.di(cerca(id));
    }

    /** elenca gli appartamenti della struttura (consultazione in Angular). */
    @GetMapping("/{id}/appartamenti")
    public List<AppartamentoDto> appartamentiDellaStruttura(@PathVariable Long id) {
        cerca(id);
        return appartamenti.findByStrutturaIdOrderByNumeroAsc(id).stream()
                .map(AppartamentoDto::di)
                .toList();
    }

    /** CREA una struttura; 409 se il nome è già presente, 400 se la fascia non è 1..5. */
    @PostMapping
    public ResponseEntity<StrutturaDto> crea(@RequestBody StrutturaDto dto) {
        controllaFascia(dto.fascia());
        if (strutture.existsByNome(dto.nome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "nome già presente: " + dto.nome());
        }
        Struttura salvata = strutture.save(dto.aEntita());
        return ResponseEntity.created(URI.create("/api/strutture/" + salvata.getId()))
                .body(StrutturaDto.di(salvata));
    }

    /** MODIFICA tutti i campi di una struttura esistente. */
    @PutMapping("/{id}")
    public StrutturaDto aggiorna(@PathVariable Long id, @RequestBody StrutturaDto dto) {
        controllaFascia(dto.fascia());
        Struttura s = cerca(id);
        s.setNome(dto.nome());
        s.setLocalita(dto.localita());
        s.setTipo(dto.tipo());
        s.setFascia(dto.fascia());
        s.setServizi(dto.servizi());
        return StrutturaDto.di(strutture.save(s));
    }

    /** c) aggiorna solo la fascia della struttura identificata dal nome. */
    @PatchMapping("/nome/{nome}/fascia")
    public StrutturaDto aggiornaFascia(@PathVariable String nome, @RequestParam Integer fascia) {
        controllaFascia(fascia);
        Struttura s = strutture.findByNome(nome).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "struttura non trovata: " + nome));
        s.setFascia(fascia);
        return StrutturaDto.di(strutture.save(s));
    }

    /** CANCELLA una struttura per id (con i suoi appartamenti). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> elimina(@PathVariable Long id) {
        strutture.delete(cerca(id));
        return ResponseEntity.noContent().build();
    }

    /** d) cancella la struttura identificata dal nome. */
    @DeleteMapping("/nome/{nome}")
    public ResponseEntity<Void> eliminaPerNome(@PathVariable String nome) {
        Struttura s = strutture.findByNome(nome).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "struttura non trovata: " + nome));
        strutture.delete(s);
        return ResponseEntity.noContent().build();
    }

    private Struttura cerca(Long id) {
        return strutture.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "struttura non trovata: " + id));
    }

    private static void controllaFascia(Integer fascia) {
        if (fascia == null || fascia < 1 || fascia > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "la fascia deve essere tra 1 e 5");
        }
    }
}
