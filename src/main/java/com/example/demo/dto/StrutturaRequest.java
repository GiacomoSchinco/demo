package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Dati accettati dal client per creare o aggiornare una struttura. */
public record StrutturaRequest(
        @NotBlank String nome,
        @NotBlank String localita,
        @NotBlank String tipo,
        @NotNull @Min(1) @Max(5) Integer fascia,
        String servizi
) {
}
