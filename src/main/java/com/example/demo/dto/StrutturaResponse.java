package com.example.demo.dto;

/** Dati restituiti al client dopo una richiesta sulle strutture. */
public record StrutturaResponse(
        Long id,
        String nome,
        String localita,
        String tipo,
        Integer fascia,
        String servizi
) {
}
