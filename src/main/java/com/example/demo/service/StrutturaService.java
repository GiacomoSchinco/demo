package com.example.demo.service;

import com.example.demo.dto.StrutturaRequest;
import com.example.demo.dto.StrutturaResponse;
import com.example.demo.mapper.StrutturaMapper;
import com.example.demo.model.Struttura;
import com.example.demo.repository.StrutturaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Tutta la logica delle strutture: validazioni, ricerca, salvataggio, cancellazione.
 * Il controller si limita a ricevere la richiesta HTTP e a restituire il risultato.
 */
@Service
@Transactional(readOnly = true)
public class StrutturaService {

    private final StrutturaRepository strutture;
    private final StrutturaMapper mapper;

    public StrutturaService(StrutturaRepository strutture, StrutturaMapper mapper) {
        this.strutture = strutture;
        this.mapper = mapper;
    }

    /** Elenca tutte le strutture. */
    public List<StrutturaResponse> findAll() {
        return strutture.findAll().stream().map(mapper::toResponse).toList();
    }

    /** Elenca le strutture con la fascia indicata. */
    public List<StrutturaResponse> findByFascia(Integer fascia) {
        return strutture.findByFasciaOrderByNomeAsc(fascia).stream()
                .map(mapper::toResponse)
                .toList();
    }

    /** Legge una struttura per id; 404 se non esiste. */
    public StrutturaResponse findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public StrutturaResponse create(StrutturaRequest request) {
        if (strutture.existsByNome(request.nome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "nome già presente: " + request.nome());
        }
        return mapper.toResponse(strutture.save(mapper.toEntity(request)));
    }

    @Transactional
    public StrutturaResponse update(Long id, StrutturaRequest request) {
        Struttura entity = getById(id);
        if (!entity.getNome().equals(request.nome()) && strutture.existsByNome(request.nome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "nome già presente: " + request.nome());
        }
        entity.setNome(request.nome());
        entity.setLocalita(request.localita());
        entity.setTipo(request.tipo());
        entity.setFascia(request.fascia());
        entity.setServizi(request.servizi());
        return mapper.toResponse(strutture.save(entity));
    }

    /** Aggiorna solo la fascia della struttura identificata dal nome. */
    @Transactional
    public StrutturaResponse updateFasciaByNome(String nome, Integer fascia) {
        checkFascia(fascia);
        Struttura entity = getByNome(nome);
        entity.setFascia(fascia);
        return mapper.toResponse(strutture.save(entity));
    }

    @Transactional
    public void deleteById(Long id) {
        strutture.delete(getById(id));
    }

    /** Cancella la struttura identificata dal nome. */
    @Transactional
    public void deleteByNome(String nome) {
        strutture.delete(getByNome(nome));
    }

    private Struttura getById(Long id) {
        return strutture.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "struttura non trovata: " + id));
    }

    private Struttura getByNome(String nome) {
        return strutture.findByNome(nome).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "struttura non trovata: " + nome));
    }

    private static void checkFascia(Integer fascia) {
        if (fascia == null || fascia < 1 || fascia > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "la fascia deve essere tra 1 e 5");
        }
    }
}
