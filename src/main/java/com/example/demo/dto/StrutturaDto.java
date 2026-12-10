package com.example.demo.dto;

import com.example.demo.model.Struttura;

/**
 * DTO della struttura: usato sia in ingresso (senza id) sia in uscita (con id).
 */
public record StrutturaDto(Long id, String nome, String localita, String tipo,
                           Integer fascia, String servizi) {

    /** Entity -> DTO: si usa quando si risponde al client. */
    public static StrutturaDto fromEntity(Struttura entity) {
        return new StrutturaDto(entity.getId(), entity.getNome(), entity.getLocalita(),
                entity.getTipo(), entity.getFascia(), entity.getServizi());
    }

    /** DTO -> nuova Entity: si usa quando arriva una richiesta. */
    public Struttura toEntity() {
        Struttura entity = new Struttura();
        entity.setNome(nome);
        entity.setLocalita(localita);
        entity.setTipo(tipo);
        entity.setFascia(fascia);
        entity.setServizi(servizi);
        return entity;
    }
}
