# Portfolio Manager — Gestore Portafogli Titoli

Applicazione full-stack per la gestione di portafogli titoli clienti, costruita con **Spring Boot 3** e **Angular 17**.

---

## Stack tecnologico

| Layer      | Tecnologia                              |
|------------|-----------------------------------------|
| Backend    | Spring Boot 3.2, Java 17, Spring Data JPA |
| Database   | H2 (dev) / PostgreSQL (prod)            |
| Frontend   | Angular 17 (Standalone Components)     |
| Build      | Maven (BE) — Angular CLI (FE)           |

---

## Struttura del progetto

```
portfolio-manager/
├── backend/                  ← Spring Boot
│   ├── pom.xml
│   └── src/main/java/com/portfoliomanager/
│       ├── entity/           ← JPA Entities
│       │   ├── Cliente.java
│       │   ├── Portafoglio.java
│       │   ├── Titolo.java
│       │   ├── Posizione.java
│       │   └── Transazione.java
│       ├── dto/              ← Request/Response DTOs
│       ├── repository/       ← Spring Data Repositories
│       ├── service/          ← Business Logic
│       │   ├── ClienteService.java
│       │   ├── PortafoglioService.java
│       │   ├── TitoloService.java
│       │   ├── TransazioneService.java
│       │   └── DashboardService.java
│       ├── controller/       ← REST Controllers
│       ├── config/           ← DataLoader (dati di esempio)
│       └── exception/        ← GlobalExceptionHandler
│
└── frontend/                 ← Angular 17
    └── src/app/
        ├── core/
        │   ├── models/       ← TypeScript Interfaces
        │   └── services/     ← HTTP Services
        └── features/
            ├── dashboard/    ← KPI e panoramica
            ├── clienti/      ← CRUD clienti
            ├── portafogli/   ← Portafogli + posizioni
            ├── titoli/       ← Anagrafica strumenti
            └── transazioni/  ← Acquisti/Vendite
```

---

## Modello dati

```
Cliente (1) ──── (N) Portafoglio (1) ──── (N) Posizione
                       │                         │
                       └── (N) Transazione ───── Titolo
```

### Entità principali

- **Cliente** — anagrafica, profilo di rischio (Conservativo/Moderato/Aggressivo)
- **Portafoglio** — container di posizioni per cliente, con stato ATTIVO/SOSPESO/CHIUSO
- **Titolo** — strumento finanziario (Azione, Obbligazione, ETF, Fondo…)
- **Posizione** — quantità e prezzo medio di carico per titolo nel portafoglio
- **Transazione** — ogni operazione di acquisto, vendita, dividendo o cedola

---

## API REST

| Metodo | Endpoint                            | Descrizione                  |
|--------|-------------------------------------|------------------------------|
| GET    | /api/clienti                        | Lista clienti                |
| POST   | /api/clienti                        | Crea cliente                 |
| PUT    | /api/clienti/{id}                   | Aggiorna cliente             |
| DELETE | /api/clienti/{id}                   | Elimina cliente              |
| GET    | /api/portafogli                     | Lista portafogli             |
| GET    | /api/portafogli/cliente/{id}        | Portafogli per cliente       |
| POST   | /api/portafogli                     | Crea portafoglio             |
| GET    | /api/titoli                         | Lista titoli                 |
| GET    | /api/titoli/search?q=               | Ricerca titoli               |
| POST   | /api/transazioni                    | Esegui operazione            |
| GET    | /api/transazioni/portafoglio/{id}   | Storico transazioni          |
| GET    | /api/dashboard                      | KPI e statistiche            |

---

## Avvio rapido

### Backend

```bash
cd backend
mvn spring-boot:run
```

- API disponibile su: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
- Al primo avvio viene caricato automaticamente un set di dati di esempio (3 clienti, 4 portafogli, 6 titoli, posizioni e transazioni)

### Frontend

```bash
cd frontend
npm install
ng serve
```

- App disponibile su: `http://localhost:4200`

---

## Funzionalità

### Dashboard
- Totale clienti, portafogli, patrimonio gestito
- Plusvalenza complessiva
- Top 5 portafogli per valore
- Migliori performance giornaliere per titolo

### Clienti
- CRUD completo con validazione
- Profilo di rischio (Conservativo / Moderato / Aggressivo)
- Riepilogo portafogli e valore totale associato

### Portafogli
- Creazione e associazione a cliente
- Calcolo automatico valore attuale, plusvalenza lorda e percentuale
- Dettaglio posizioni con P/L per singolo titolo

### Titoli
- Anagrafica strumenti finanziari (Azioni, Obbligazioni, ETF…)
- Prezzi correnti e variazione giornaliera

### Transazioni
- Acquisto/Vendita con aggiornamento automatico del Prezzo Medio di Carico
- Gestione dividendi e cedole
- Storico per portafoglio

---

## Configurazione database PostgreSQL (produzione)

In `application.properties`, sostituire la sezione H2 con:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/portfoliodb
spring.datasource.username=postgres
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=false
```
