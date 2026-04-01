# Test Data Management — Polyglot Persistence per l'Automazione dei Test

Progetto di tesi triennale in **Ingegneria Informatica** presso l'Università Mercatorum.

**Candidato:** Niccolò Incanti
**A.A.:** 2025/2026

---

## Descrizione

Questo repository contiene il codice sorgente sviluppato a supporto della tesi *"Analisi comparativa e progettazione di un sistema di Test Data Management per l'automazione dei test"*.

Il progetto propone un'architettura **Polyglot Persistence** che sostituisce l'approccio tradizionale basato su file CSV con un sistema ibrido composto da:

- **PostgreSQL** — gestione dei dati strutturati, vincoli di integrità referenziale e pre-filtering dei dati corrotti.
- **MongoDB** — storicizzazione dei payload destrutturati (risposte API, DOM HTML, stack trace) per il debugging post-mortem.

La validazione sperimentale è stata condotta automatizzando i test sulla piattaforma e-commerce [Automation Exercise](https://automationexercise.com/).

## Struttura del Progetto

```
progettoTesi/
├── src/
│   ├── main/java/
│   │   ├── db/                  # Singleton per PostgreSQL e MongoDB
│   │   ├── dao/                 # Data Access Object (CRUD)
│   │   ├── model/               # Entità di dominio (TestExecution, TestPayload)
│   │   └── service/             # Service Layer e orchestrazione Polyglot
│   └── test/java/               # Test case (TC01–TC04), Benchmark Suite
├── docker-compose.yml           # Container PostgreSQL e MongoDB
├── pom.xml                      # Dipendenze Maven
└── README.md
```

## Requisiti

- Java
- Maven
- Docker e Docker Compose
- Google Chrome (per i test Selenium)

## Setup Rapido

```bash
# 1. Avvio dei database
docker-compose up -d

# 2. Generazione del dataset di test
mvn compile exec:java -Dexec.mainClass="DataGenerator"

# 3. Esecuzione del benchmark
mvn compile exec:java -Dexec.mainClass="ThesisBenchmarkSuite"
```

## Tecnologie Utilizzate

| Tecnologia | Ruolo |
|---|---|
| PostgreSQL 15 | Primary Datastore (dati strutturati, vincoli ACID) |
| MongoDB 6 | Log & Payload Store (dati destrutturati) |
| Java | Linguaggio di implementazione |
| Selenium | Automazione browser (test E2E) |
| JUnit 5 | Framework di test |
| REST Assured | Test API |
| Maven | Build e gestione dipendenze |
| Docker | Containerizzazione dei database |
