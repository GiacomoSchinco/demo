package com.example.demo.service;

import com.example.demo.dto.AppartamentoDto;
import com.example.demo.dto.StrutturaDto;
import com.example.demo.model.Struttura;
import com.example.demo.repository.AppartamentoRepository;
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
    private final AppartamentoRepository appartamenti;

    public StrutturaService(StrutturaRepository strutture,
                            AppartamentoRepository appartamenti) {
        this.strutture = strutture;
        this.appartamenti = appartamenti;
    }

    /** Elenca le strutture; se localita è valorizzata filtra per città. */
    public List<StrutturaDto> findAll(String localita) {
        List<Struttura> trovate = (localita == null || localita.isBlank())
                ? strutture.findAll()
                : strutture.findByLocalitaIgnoreCase(localita);
        return trovate.stream().map(StrutturaDto::fromEntity).toList();
    }

    /** Elenca le strutture con la fascia indicata. */
    public List<StrutturaDto> findByFascia(Integer fascia) {
        return strutture.findByFasciaOrderByNomeAsc(fascia).stream()
                .map(StrutturaDto::fromEntity)
                .toList();
    }

    /** Legge una struttura per id; 404 se non esiste. */
    public StrutturaDto findById(Long id) {
        return StrutturaDto.fromEntity(getById(id));
    }

    /** Elenca gli appartamenti della struttura; 404 se la struttura non esiste. */
    public List<AppartamentoDto> findAppartamenti(Long id) {
        getById(id);
        return appartamenti.findByStrutturaIdOrderByNumeroAsc(id).stream()
                .map(AppartamentoDto::fromEntity)
                .toList();
    }

    @Transactional
    public StrutturaDto create(StrutturaDto dto) {
        checkFascia(dto.fascia());
        if (strutture.existsByNome(dto.nome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "nome già presente: " + dto.nome());
        }
        return StrutturaDto.fromEntity(strutture.save(dto.toEntity()));
    }

    @Transactional
    public StrutturaDto update(Long id, StrutturaDto dto) {
        checkFascia(dto.fascia());
        Struttura entity = getById(id);
        if (!entity.getNome().equals(dto.nome()) && strutture.existsByNome(dto.nome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "nome già presente: " + dto.nome());
        }
        entity.setNome(dto.nome());
        entity.setLocalita(dto.localita());
        entity.setTipo(dto.tipo());
        entity.setFascia(dto.fascia());
        entity.setServizi(dto.servizi());
        return StrutturaDto.fromEntity(strutture.save(entity));
    }

    /** Aggiorna solo la fascia della struttura identificata dal nome. */
    @Transactional
    public StrutturaDto updateFasciaByNome(String nome, Integer fascia) {
        checkFascia(fascia);
        Struttura entity = getByNome(nome);
        entity.setFascia(fascia);
        return StrutturaDto.fromEntity(strutture.save(entity));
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
