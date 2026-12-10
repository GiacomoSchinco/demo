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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
    void rifiutaCampiObbligatoriMancanti() throws Exception {
        mvc.perform(post("/api/strutture")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":" ","localita":"Parma","tipo":"hotel","fascia":3}
                                """))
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
    void elencaTutteLeStruttureConIdENome() throws Exception {
        mvc.perform(get("/api/strutture"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].nome").exists());
    }

    @Test
    void leggeAggiornaECancellaUnaStrutturaPerId() throws Exception {
        long id = creaStruttura("Hotel CRUD", "Parma", 2);

        mvc.perform(get("/api/strutture/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Hotel CRUD"));

        mvc.perform(put("/api/strutture/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(struttura("Hotel CRUD", "Parma", 4)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fascia").value(4));

        mvc.perform(delete("/api/strutture/" + id))
                .andExpect(status().isNoContent());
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

}
