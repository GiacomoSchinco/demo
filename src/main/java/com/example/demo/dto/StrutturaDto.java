package com.example.demo.dto;

import com.example.demo.model.Struttura;

/**
 * DTO della struttura: usato sia in ingresso (senza id) sia in uscita (con id).
 */
public record StrutturaDto(Long id, String nome, String localita, String tipo,
                           Integer fascia, String servizi) {

    public static StrutturaDto di(Struttura s) {
        return new StrutturaDto(s.getId(), s.getNome(), s.getLocalita(),
                s.getTipo(), s.getFascia(), s.getServizi());
    }

    public Struttura aEntita() {
        Struttura s = new Struttura();
        s.setNome(nome);
        s.setLocalita(localita);
        s.setTipo(tipo);
        s.setFascia(fascia);
        s.setServizi(servizi);
        return s;
    }
}
