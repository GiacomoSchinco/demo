# Guida rapida — Esame "Vacanze" con Spring Boot + H2

Tutto quello che serve per svolgere la prova e, soprattutto, **per adattarla in fretta** se la traccia cambia dominio (es. `Struttura` → `Macchina`).

---

## 1. Mappa del progetto

```
src/main/java/com/example/demo/
├── DemoApplication.java                 avvio Spring Boot
├── model/
│   ├── Struttura.java                   entità lato 1 della relazione
│   └── Appartamento.java                entità lato N (qui sta la FK struttura_id)
├── repository/
│   ├── StrutturaRepository.java          query derivate dal nome del metodo
│   └── AppartamentoRepository.java
├── dto/
│   ├── StrutturaDto.java                record + fromEntity/toEntity
│   └── AppartamentoDto.java
├── service/
│   ├── StrutturaService.java            logica: validazioni, ricerca, CRUD
│   └── AppartamentoService.java
├── controller/
│   ├── StrutturaController.java         solo HTTP: delega al service
│   └── AppartamentoController.java
└── config/
    └── OpenApiConfig.java               titolo e descrizione di Swagger
src/main/resources/
├── application.properties               H2 su file + console
└── data.sql                             dati di esempio (3 località × 2 strutture)
src/test/java/com/example/demo/
└── ApiTest.java                         test di integrazione (H2 in memoria)
schinco-giacomo.sql                      query SQL punti 5 e 6
postman/Vacanze.postman_collection.json  collection Postman (punto 4)
```

### Perché questi file

`Controller → Service → Repository → Entity`, con il DTO usato solo agli estremi (ingresso/uscita HTTP).

- **Controller**: solo HTTP. Un metodo per endpoint, una riga: `return service.xxx(...)`. Nessun `if`, nessun `orElseThrow`, nessuna regola di business.
- **Service**: tutte le regole (fascia 1..5, nome/numero univoci, 404) e le transazioni (`@Transactional`).
- **Repository**: solo accesso al DB, query derivate dal nome del metodo.
- **DTO**: `fromEntity(...)` e `toEntity()` fanno da mapper, quindi non serve una classe `Mapper`.
- **Config**: solo `OpenApiConfig` per il titolo di Swagger. La documentazione degli endpoint la genera springdoc leggendo le annotazioni `@GetMapping`/`@PostMapping` ecc.

Niente validazione con annotazioni: le regole stanno nel service, in un `if` leggibile.

---

## 2. Avvio

```powershell
.\mvnw.cmd spring-boot:run
```

- API: `http://localhost:8080/api/strutture`
- **Swagger UI: `http://localhost:8080/swagger-ui/index.html`** — elenca tutti gli endpoint e permette di provarli (Try it out) senza Postman
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 Console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:file:./data/testdb`
  - User: `sa` — Password: vuota
- Test: `.\mvnw.cmd test` (usano un DB in memoria, non toccano `./data/testdb`)

---

## 3. Endpoint disponibili

| Punto traccia | Metodo | URL | Esito |
|---|---|---|---|
| 2 – CRUD | GET | `/api/strutture` | 200, elenco (con `?localita=` filtra) |
| 2 – CRUD | GET | `/api/strutture/{id}` | 200 / 404 |
| 2 – CRUD | POST | `/api/strutture` | 201 + `Location` / 409 nome duplicato / 400 fascia |
| 2 – CRUD | PUT | `/api/strutture/{id}` | 200 / 404 |
| 2 – CRUD | DELETE | `/api/strutture/{id}` | 204 / 404 |
| 3b | GET | `/api/strutture/fascia/{fascia}` | 200 |
| 3c | PATCH | `/api/strutture/nome/{nome}/fascia?fascia=3` | 200 / 404 |
| 3d | DELETE | `/api/strutture/nome/{nome}` | 204 / 404 |
| 3e | GET | `/api/strutture` | id + nome + resto |
| opzionale | GET | `/api/strutture/{id}/appartamenti` | elenco appartamenti |
| appartamenti | GET/POST/PUT/DELETE | `/api/appartamenti[/{id}]` | CRUD, `?strutturaId=` filtra |

### Esempi `curl` / Postman

```bash
# POST
curl -X POST http://localhost:8080/api/strutture \
  -H "Content-Type: application/json" \
  -d '{"nome":"Hotel Panorama","localita":"Genova","tipo":"hotel","fascia":5,"servizi":"piscina"}'

# PATCH fascia per nome
curl -X PATCH "http://localhost:8080/api/strutture/nome/Hotel%20Panorama/fascia?fascia=3"

# DELETE per nome
curl -X DELETE "http://localhost:8080/api/strutture/nome/Hotel%20Panorama"
```

### Swagger: provare gli endpoint dal browser

Apri `http://localhost:8080/swagger-ui/index.html`: trovi tutti gli endpoint raggruppati per controller,
con i parametri già descritti e il pulsante **Try it out** per eseguirli senza Postman.

Come è fatto (due soli pezzi):

1. dipendenza in `pom.xml`:
   ```xml
   <dependency>
       <groupId>org.springdoc</groupId>
       <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
       <version>3.2.1</version>
   </dependency>
   ```
   La versione 3.x è l'unica compatibile con Spring Boot 4 (per Boot 3 si usa la 2.x).

2. `config/OpenApiConfig.java` per titolo e descrizione:
   ```java
   @Bean
   public OpenAPI vacanzeApi() {
       return new OpenAPI().info(new Info()
               .title("Vacanze API").version("1.0")
               .description("Gestione strutture e appartamenti"));
   }
   ```

I singoli endpoint **non** vanno annotati: springdoc li ricava da `@GetMapping`/`@PostMapping`,
dai `@PathVariable` e dai tipi di ritorno. Se vuoi aggiungere una descrizione per endpoint,
basta `@Operation(summary = "...")`.

---

## 4. Adattare il progetto a un dominio nuovo (procedura da 10 minuti)

L'architettura **non cambia mai**. Cambia solo il vocabolario. Ordine da seguire:

| # | Azione | Tempo |
|---|---|---|
| 1 | Rinomina i file `Struttura*` → `X*` e `Appartamento*` → `Y*` (model, repository, dto, service, controller) | 1 min |
| 2 | Find & replace in tutto il progetto (3 giri, vedi sotto) | 2 min |
| 3 | Nel `model`: cambia campi e tipi (tabella §4.2) | 3 min |
| 4 | In `data.sql`: cambia **solo i valori**, non la struttura degli INSERT | 2 min |
| 5 | Cancella `data/testdb.mv.db` e riavvia | 30 s |
| 6 | Rifai i 5 test (Postman o H2 Console) | 2 min |

### 4.1 Find & replace: l'ordine conta

1. `struttura_id` → `macchina_id` (prima di tutto, altrimenti il giro 2 lo spezza)
2. `Struttura` → `Macchina` (maiuscola: classi, tipi, `StrutturaDto`, `StrutturaRepository`)
3. `struttura` → `macchina` (minuscola: variabili, `strutturaId`, URL)

Poi controlla a mano solo questi punti:
- `@RequestMapping("/api/...")` nei due controller
- nomi dei parametri nei `@PathVariable` / `@RequestParam`
- messaggi dentro `ResponseStatusException`
- la stringa `mappedBy = "..."` nel `@OneToMany` (deve combaciare col nome del campo nel lato N)

### 4.2 Da attributo della traccia a codice

| Se la traccia dice… | Java | Annotazione |
|---|---|---|
| "identificativo univoco" | `String nome` | `@Column(nullable = false, unique = true, length = 100)` |
| "numero / anno / quantità" | `Integer n` | `@Column(nullable = false)` |
| "prezzo / metri / importo" | `BigDecimal n` | `@Column(nullable = false, precision = 10, scale = 2)` |
| "data" | `LocalDate d` | `@Column(nullable = false)` |
| "sì/no, disponibile" | `Boolean b` | `@Column(nullable = false)` |
| "lista di voci separate da un token" | `String servizi` | `@Column(length = 500)` — resta stringa, non si normalizza |
| "testo libero" | `String` | `@Column(length = 100)` |

Due regole che valgono sempre:
- **vincolo "va da X a Y"** → nessuna annotazione: basta l'`if` in `checkFascia()` nel **service**.
- **relazione 1:N** → `@ManyToOne` + `@JoinColumn` sul lato N, `@OneToMany(mappedBy=...)` sul lato 1. Se la traccia **non** ha la seconda entità, cancelli i due campi e i 5 file di `Y` (model, repository, dto, service, controller).

### 4.3 Esempio: la traccia dice "Macchina"

Attributi: `id, targa (univoca), marca, modello, anno, prezzo` + `Noleggio (id, codice, giorni, prezzo, macchina_id)`.

**model/Macchina.java** — copi da `Struttura` e cambi solo i campi:

```java
@Column(nullable = false, unique = true, length = 20)
private String targa;

@Column(nullable = false, length = 30)
private String marca;

@Column(nullable = false, length = 50)
private String modello;

@Column(nullable = false)
private Integer anno;

@Column(nullable = false, precision = 10, scale = 2)
private BigDecimal prezzo;

@OneToMany(mappedBy = "macchina", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Noleggio> noleggi = new ArrayList<>();
```

**repository/MacchinaRepository.java**

```java
Optional<Macchina> findByTarga(String targa);
boolean existsByTarga(String targa);
List<Macchina> findByMarcaOrderByModelloAsc(String marca);
List<Macchina> findByAnnoOrderByModelloAsc(Integer anno);
```

Spring Data traduce il nome del metodo in SQL: `findBy` + campo + `OrderBy` + campo. Non si scrive nessuna query.

**service/MacchinaService.java** — qui vive la logica:

```java
// elenco filtrato: nessuna regola, solo query + conversione
@Transactional(readOnly = true)
public List<MacchinaDto> findByMarca(String marca) {
    return macchine.findByMarcaOrderByModelloAsc(marca).stream()
            .map(MacchinaDto::fromEntity).toList();
}

// aggiornamento mirato: 404 e salvataggio stanno qui, non nel controller
@Transactional
public MacchinaDto updatePrezzoByTarga(String targa, BigDecimal prezzo) {
    Macchina entity = macchine.findByTarga(targa).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "macchina non trovata: " + targa));
    entity.setPrezzo(prezzo);
    return MacchinaDto.fromEntity(macchine.save(entity));
}
```

**controller/MacchinaController.java** — solo HTTP, una riga per endpoint:

```java
@GetMapping("/marca/{marca}")                       // era /fascia/{fascia}
public List<MacchinaDto> perMarca(@PathVariable String marca) {
    return service.findByMarca(marca);
}

@PatchMapping("/targa/{targa}/prezzo")              // era /nome/{nome}/fascia
public MacchinaDto aggiornaPrezzo(@PathVariable String targa,
                                  @RequestParam BigDecimal prezzo) {
    return service.updatePrezzoByTarga(targa, prezzo);
}
```

### 4.4 Cosa resta identico (si ricopia)

- `DemoApplication.java`
- `application.properties` (URL H2, console, `ddl-auto=update`, init di `data.sql`)
- lo scheletro del controller (**solo HTTP**): `@RestController`, `@RequestMapping`, `elenco()`, `perId()`, `crea()`, `aggiorna()`, `elimina()`, e ogni metodo è `return service.xxx(...)`
- lo scheletro del service: `@Service`, `@Transactional`, i `ResponseStatusException` per 404/409/400
- **la convenzione del DTO**, identica per ogni entità: `static XDto fromEntity(X entity)` per le risposte e `X toEntity()` per le richieste. Sono i due metodi che fanno da mapper, quindi non serve una classe `Mapper`.
- la forma di `data.sql`: `INSERT ... SELECT ... WHERE NOT EXISTS`
- `ApiTest.java`: cambiano solo le stringhe JSON e gli URL

---

## 5. Le 4 cose che la traccia può davvero cambiare

1. **L'identificatore usato negli endpoint "per nome"**: `nome` → `targa`, `codice`, `email`. Cambia il nome del campo, il `@PathVariable` e il `findByX`.
2. **L'attributo su cui filtrare**: `fascia` (Integer) → `marca` (String). Cambia il tipo del parametro e il metodo del repository.
3. **Il vincolo di unicità**: "unico globalmente" → `unique = true`; "unico per struttura" → `@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"struttura_id", "numero"}))` e il controller deve passare anche l'id padre. È l'unico caso che richiede una riga in più.
4. **La presenza della seconda entità**: se non c'è, elimina `@OneToMany`, `@ManyToOne`, i file del lato N e l'endpoint `/{id}/...`.

---

## 6. Database H2: gestione pratica

### Persistenza: è già su file
La riga che conta in `application.properties`:

```properties
spring.datasource.url=jdbc:h2:file:./data/testdb;AUTO_SERVER=TRUE
```

- `jdbc:h2:file:./data/testdb` → il DB è **su disco** in `./data/testdb.mv.db`: i dati sopravvivono a stop/riavvio dell'app.
- `AUTO_SERVER=TRUE` → più processi possono aprire lo stesso file: serve per usare la **H2 Console** mentre l'app è in esecuzione (altrimenti dà "database is already in use").

Le alternative da **non** usare se serve persistenza:

| URL | Comportamento |
|---|---|
| `jdbc:h2:mem:testdb` | tutto in RAM, sparisce allo stop |
| `jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1` | resta in RAM anche senza connessioni, ma sparisce allo stop |
| `jdbc:h2:file:./data/testdb` | **persistente** (configurazione attuale) |

> Attenzione a un solo caso: se termini il processo Java **bruscamente** (kill) nell'istante
> successivo a un INSERT, H2 può non aver ancora scritto quel commit su disco e la riga
> sparisce al riavvio. Con uno stop normale (Ctrl+C / pulsante Stop dell'IDE) i dati sono
> sempre al sicuro. Se devi uccidere il processo, aspetta un secondo dopo l'ultima scrittura.

### Come dimostrare la persistenza davanti al docente

1. `POST /api/strutture` con una struttura nuova.
2. Ferma l'app (Ctrl+C).
3. Riavvia.
4. `GET /api/strutture` → la struttura è ancora lì, con lo stesso id.

Verifica diretta del file, ad app spenta:

```powershell
java -cp "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar" `
  org.h2.tools.Shell -url "jdbc:h2:file:./data/testdb" -user sa -password "" `
  -sql "SELECT * FROM struttura;"
```

### Reset

- I file in `data/` sono già in `.gitignore`.
- **Reset pulito** (consigliato ogni volta che cambi le entità):
  ```powershell
  Remove-Item 'data\*' -Force
  .\mvnw.cmd spring-boot:run
  ```
  Hibernate ricrea le tabelle, `data.sql` ricarica i dati.
- `ddl-auto=update` **aggiunge** colonne/tabelle ma non le elimina né cambia i tipi: se hai cambiato un tipo, cancella il DB.
- `data.sql` **non** deve inserire gli `id`: lasciandoli all'identity i nuovi `INSERT` dell'applicazione non collidono con le chiavi esistenti.
- Se uccidi il processo Java di forza e poi l'identity dà conflitti: cancella `data/testdb.mv.db`.

---

## 7. Query SQL (`schinco-giacomo.sql`)

Il file contiene il DDL e le query dei punti 5 e 6, già eseguite su H2:

| Punto | Query |
|---|---|
| 5a | `INSERT INTO struttura ...` |
| 5b | strutture di una località |
| 5c | strutture di una località con una certa fascia |
| 6a | nuovo appartamento collegato alla struttura (sottoquery sul nome) |
| 6b | `SELECT DISTINCT tipo` degli appartamenti di una struttura |
| 6c | appartamenti di una tipologia in una località, con nome struttura, prezzo, metri, servizi |
| 6d | strutture della località con almeno un appartamento ≤ soglia (`SELECT DISTINCT` per non duplicare) |
| 6e | strutture della località con fascia ≥ a quella indicata |

Come provarle: H2 Console → incolla la query → Run. In alternativa, da terminale:

```powershell
java -cp "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar" `
  org.h2.tools.Shell -url "jdbc:h2:file:./data/testdb" -user sa -password "" `
  -sql "SELECT * FROM struttura WHERE localita = 'Roma';"
```

---

## 8. Errori tipici e soluzione

| Errore | Causa | Rimedio |
|---|---|---|
| `Unique index or primary key violation` al primo POST | `data.sql` inserisce gli `id` e l'identity resta indietro | non inserire gli `id` in `data.sql`; reset DB |
| `Port 8080 was already in use` | altra istanza avviata | chiudi l'altra, oppure `--server.port=8099` |
| `Table "STRUTTURA" not found` | DB creato da una versione precedente o file corrotto | cancella `data/*.db` e riavvia |
| 500 invece di 404 | manca `orElseThrow(() -> new ResponseStatusException(NOT_FOUND, ...))` | usa gli helper `cerca(id)` |
| `mappedBy` sbagliato → colonna duplicata | il valore di `mappedBy` non coincide col campo del lato N | deve essere il **nome del campo** (`struttura`), non della tabella |
| `LazyInitializationException` | entità con `@ManyToOne` letta fuori dalla sessione | sui repository dell'appartamento c'è `@EntityGraph(attributePaths = "struttura")` |

---

## 9. Checklist finale prima di consegnare

- [ ] `.\mvnw.cmd test` verde
- [ ] partenza da DB vuoto: i dati di esempio ci sono (3 località × 2 strutture)
- [ ] POST / GET / PATCH / DELETE provati su Postman
- [ ] H2 Console: query di `schinco-giacomo.sql` eseguite senza errori
- [ ] `schinco-giacomo.sql` con nome e cognome corretti
- [ ] nessun `id` scritto a mano in `data.sql`
- [ ] `data/` non committato
