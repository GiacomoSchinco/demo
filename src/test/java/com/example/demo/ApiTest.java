package com.example.demo;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test degli endpoint: controller + repository + H2 in memoria (data.sql carica i dati di esempio).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

    @Autowired
    private MockMvc mvc;

    private static String struttura(String nome, String localita, int fascia) {
        return """
                {"nome":"%s","localita":"%s","tipo":"hotel","fascia":%d,"servizi":"wi-fi"}
                """.formatted(nome, localita, fascia);
    }

    private long creaStruttura(String nome, String localita, int fascia) throws Exception {
        String risposta = mvc.perform(post("/api/strutture")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(struttura(nome, localita, fascia)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.parse(risposta).read("$.id", Long.class);
    }

    private void creaAppartamento(long strutturaId, String numero) throws Exception {
        mvc.perform(post("/api/appartamenti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numero":"%s","piano":0,"tipo":"doppia","metri":25.00,
                                 "servizi":"colazione inclusa","prezzo":80.00,"strutturaId":%d}
                                """.formatted(numero, strutturaId)))
                .andExpect(status().isCreated());
    }

    @Test
    void creaStrutturaEProtettaDalNomeDuplicato() throws Exception {
        creaStruttura("Hotel Nuovo Test", "Parma", 3);

        mvc.perform(post("/api/strutture").contentType(MediaType.APPLICATION_JSON)
                        .content(struttura("Hotel Nuovo Test", "Parma", 3)))
                .andExpect(status().isConflict());
    }

    @Test
    void rifiutaFasciaFuoriIntervallo() throws Exception {
        mvc.perform(post("/api/strutture").contentType(MediaType.APPLICATION_JSON)
                        .content(struttura("Hotel Fascia 9", "Parma", 9)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void elencaLeStruttureDellaFascia() throws Exception {
        mvc.perform(get("/api/strutture/fascia/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome == 'Hotel Bellavista')]").exists())
                .andExpect(jsonPath("$[?(@.nome == 'Hotel Arno')]").exists());
    }

    @Test
    void aggiornaLaFasciaTramiteIlNome() throws Exception {
        creaStruttura("Hotel Patch", "Parma", 2);

        mvc.perform(patch("/api/strutture/nome/Hotel Patch/fascia").param("fascia", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fascia").value(5));

        mvc.perform(patch("/api/strutture/nome/Inesistente/fascia").param("fascia", "3"))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminaLaStrutturaTramiteIlNome() throws Exception {
        creaStruttura("Hotel Da Cancellare", "Parma", 3);

        mvc.perform(delete("/api/strutture/nome/Hotel Da Cancellare"))
                .andExpect(status().isNoContent());

        mvc.perform(delete("/api/strutture/nome/Hotel Da Cancellare"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creaAppartamentoELoRileggeDallaStruttura() throws Exception {
        long idStruttura = creaStruttura("Residence Test", "Parma", 3);
        String appartamento = """
                {"numero":"T1","piano":0,"tipo":"doppia","metri":25.00,
                 "servizi":"colazione inclusa","prezzo":80.00,"strutturaId":%d}
                """.formatted(idStruttura);

        mvc.perform(post("/api/appartamenti")
                        .contentType(MediaType.APPLICATION_JSON).content(appartamento))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.strutturaNome").value("Residence Test"));

        mvc.perform(get("/api/strutture/" + idStruttura + "/appartamenti"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value("T1"))
                .andExpect(jsonPath("$[0].prezzo").value(80.00));

        mvc.perform(post("/api/appartamenti")
                        .contentType(MediaType.APPLICATION_JSON).content(appartamento))
                .andExpect(status().isConflict());
    }

    @Test
    void cancellandoLaStrutturaSparisconoISuoiAppartamenti() throws Exception {
        long idStruttura = creaStruttura("Residence Cascade", "Parma", 3);
        creaAppartamento(idStruttura, "C1");

        mvc.perform(delete("/api/strutture/" + idStruttura))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/appartamenti"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.numero == 'C1')]").doesNotExist());
    }
}
