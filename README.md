\# HR Employee Portal



Applicazione web full-stack per la gestione delle risorse umane e del portale dipendenti, progettata per centralizzare anagrafiche, timbrature, richieste di assenza e comunicazioni aziendali in un'unica interfaccia intuitiva.



\## Stack Tecnologico



\- \*\*Backend:\*\* Java 21, Spring Boot 3.5.6, Spring Web (REST/MVC), Spring Data JPA, Hibernate ORM, Bean Validation (`spring-boot-starter-validation`)

\- \*\*Database:\*\* MySQL 8.0, MySQL Connector/J, SQL (script DDL e DML per creazione schema e dati iniziali)

\- \*\*Frontend:\*\* HTML5, CSS3, JavaScript (Vanilla JS, Fetch API)

\- \*\*Build \& Strumenti:\*\* Maven (con Maven Wrapper `mvnw`), Spring Boot Maven Plugin, HikariCP, Git \& GitHub



\## Funzionalità principali



\- \*\*Gestione dipendenti e reparti:\*\* anagrafica completa del personale e organizzazione per reparto (`Dipendente`, `Reparto`).

\- \*\*Timbrature:\*\* registrazione e consultazione delle timbrature giornaliere in entrata e uscita (`Timbratura`).

\- \*\*Richieste di assenza:\*\* creazione, gestione e monitoraggio delle richieste di ferie, permessi o assenze (`RichiestaAssenza`).

\- \*\*Comunicazioni aziendali:\*\* pubblicazione e consultazione di avvisi e comunicazioni interne (`ComunicazioneAziendale`).



\## Anteprima dell'interfaccia



!\[Panoramica del portale HR](docs/screenshots/Screenshot1.png)

\*Vista principale del portale dipendenti e gestione risorse umane.\*



!\[Sezioni operative del portale HR](docs/screenshots/Screenshot2.png)

\*Dettaglio delle funzionalità operative per timbrature, assenze e comunicazioni.\*



\## Struttura del repository



\- `database/hr\_employee\_portal\_script.sql` — Script SQL per la creazione del database e il popolamento iniziale delle tabelle.

\- `hr-employee-portal/` — Applicazione Spring Boot full-stack:

&#x20; - `pom.xml` — Dipendenze Maven e configurazione del progetto.

&#x20; - `src/main/java/com/hrportal/controller/HrPortalController.java` — Controller per l'esposizione degli endpoint.

&#x20; - `src/main/java/com/hrportal/service/HrPortalService.java` — Layer di business logic.

&#x20; - `src/main/java/com/hrportal/entity/` — Modello dati JPA (`Dipendente`, `Reparto`, `Timbratura`, `RichiestaAssenza`, `ComunicazioneAziendale`).

&#x20; - `src/main/java/com/hrportal/repository/` — Interfacce Spring Data JPA per l'accesso ai dati.

&#x20; - `src/main/resources/static/` — Interfaccia utente (`index.html`, `app.js`, `style.css`).

&#x20; - `src/main/resources/application.properties.example` — Modello di configurazione database (senza credenziali sensibili).

\- `docs/screenshots/` — Screenshot dell'interfaccia grafica mostrati nel README.



\## Come eseguire e testare il progetto in locale



1\. \*\*Prepara il database MySQL:\*\* importa ed esegui lo script `database/hr\_employee\_portal\_script.sql` sul tuo server MySQL.

2\. \*\*Configura la connessione:\*\* duplica `hr-employee-portal/src/main/resources/application.properties.example` rinominandolo in `application.properties` (già escluso da Git nel `.gitignore`) e inserisci URL, username e password del tuo database locale.

3\. \*\*Avvia l'applicazione:\*\* posizionati nella cartella `hr-employee-portal` ed esegui Maven Wrapper:



&#x20;  ```powershell

&#x20;  cd .\\hr-employee-portal

&#x20;  .\\mvnw.cmd spring-boot:run

