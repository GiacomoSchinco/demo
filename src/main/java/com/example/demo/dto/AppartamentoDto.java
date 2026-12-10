package com.example.demo.dto;

import com.example.demo.model.Appartamento;

import java.math.BigDecimal;

/**
 * DTO dell'appartamento: in ingresso si valorizza strutturaId, in uscita
 * si riportano anche id e nome della struttura.
 */
public record AppartamentoDto(Long id, String numero, Integer piano, String tipo,
                              BigDecimal metri, String servizi, BigDecimal prezzo,
                              Long strutturaId, String strutturaNome) {

    /** Entity -> DTO: si usa quando si risponde al client. */
    public static AppartamentoDto fromEntity(Appartamento entity) {
        return new AppartamentoDto(entity.getId(), entity.getNumero(), entity.getPiano(),
                entity.getTipo(), entity.getMetri(), entity.getServizi(), entity.getPrezzo(),
                entity.getStruttura().getId(), entity.getStruttura().getNome());
    }

    /** DTO -> nuova Entity: la struttura la imposta il controller. */
    public Appartamento toEntity() {
        Appartamento entity = new Appartamento();
        entity.setNumero(numero);
        entity.setPiano(piano);
        entity.setTipo(tipo);
        entity.setMetri(metri);
        entity.setServizi(servizi);
        entity.setPrezzo(prezzo);
        return entity;
    }
}
