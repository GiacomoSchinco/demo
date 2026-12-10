package com.example.demo.service;

import com.example.demo.dto.AppartamentoDto;
import com.example.demo.model.Appartamento;
import com.example.demo.model.Struttura;
import com.example.demo.repository.AppartamentoRepository;
import com.example.demo.repository.StrutturaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Tutta la logica degli appartamenti: collegamento alla struttura, unicità del
 * numero, lettura e cancellazione.
 */
@Service
@Transactional(readOnly = true)
public class AppartamentoService {

    private final AppartamentoRepository appartamenti;
    private final StrutturaRepository strutture;

    public AppartamentoService(AppartamentoRepository appartamenti,
                               StrutturaRepository strutture) {
        this.appartamenti = appartamenti;
        this.strutture = strutture;
    }

    /** Elenca gli appartamenti; se strutturaId è valorizzato filtra per struttura. */
    public List<AppartamentoDto> findAll(Long strutturaId) {
        List<Appartamento> trovati = (strutturaId == null)
                ? appartamenti.findAll()
                : appartamenti.findByStrutturaIdOrderByNumeroAsc(strutturaId);
        return trovati.stream().map(AppartamentoDto::fromEntity).toList();
    }

    /** Legge un appartamento per id; 404 se non esiste. */
    public AppartamentoDto findById(Long id) {
        return AppartamentoDto.fromEntity(getById(id));
    }

    @Transactional
    public AppartamentoDto create(AppartamentoDto dto) {
        Struttura struttura = getStruttura(dto.strutturaId());
        if (appartamenti.existsByNumero(dto.numero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "numero già presente: " + dto.numero());
        }
        Appartamento entity = dto.toEntity();
        entity.setStruttura(struttura);
        return AppartamentoDto.fromEntity(appartamenti.save(entity));
    }

    @Transactional
    public AppartamentoDto update(Long id, AppartamentoDto dto) {
        Appartamento entity = getById(id);
        Struttura struttura = getStruttura(dto.strutturaId());
        if (!entity.getNumero().equals(dto.numero()) && appartamenti.existsByNumero(dto.numero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "numero già presente: " + dto.numero());
        }
        entity.setNumero(dto.numero());
        entity.setPiano(dto.piano());
        entity.setTipo(dto.tipo());
        entity.setMetri(dto.metri());
        entity.setServizi(dto.servizi());
        entity.setPrezzo(dto.prezzo());
        entity.setStruttura(struttura);
        return AppartamentoDto.fromEntity(appartamenti.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        appartamenti.delete(getById(id));
    }

    private Appartamento getById(Long id) {
        return appartamenti.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "appartamento non trovato: " + id));
    }

    private Struttura getStruttura(Long strutturaId) {
        return strutture.findById(strutturaId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "struttura non trovata: " + strutturaId));
    }
}
