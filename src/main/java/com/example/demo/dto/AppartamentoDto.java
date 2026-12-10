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

    public static AppartamentoDto di(Appartamento a) {
        return new AppartamentoDto(a.getId(), a.getNumero(), a.getPiano(), a.getTipo(),
                a.getMetri(), a.getServizi(), a.getPrezzo(),
                a.getStruttura().getId(), a.getStruttura().getNome());
    }

    public Appartamento aEntita() {
        Appartamento a = new Appartamento();
        a.setNumero(numero);
        a.setPiano(piano);
        a.setTipo(tipo);
        a.setMetri(metri);
        a.setServizi(servizi);
        a.setPrezzo(prezzo);
        return a;
    }
}
