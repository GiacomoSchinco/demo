package com.example.demo.mapper;

import com.example.demo.dto.StrutturaRequest;
import com.example.demo.dto.StrutturaResponse;
import com.example.demo.model.Struttura;
import org.springframework.stereotype.Component;

/** Converte senza aggiungere logica di dominio o accesso al database. */
@Component
public class StrutturaMapper {

    public StrutturaResponse toResponse(Struttura entity) {
        return new StrutturaResponse(
                entity.getId(),
                entity.getNome(),
                entity.getLocalita(),
                entity.getTipo(),
                entity.getFascia(),
                entity.getServizi()
        );
    }

    public Struttura toEntity(StrutturaRequest request) {
        Struttura entity = new Struttura();
        entity.setNome(request.nome());
        entity.setLocalita(request.localita());
        entity.setTipo(request.tipo());
        entity.setFascia(request.fascia());
        entity.setServizi(request.servizi());
        return entity;
    }
}
