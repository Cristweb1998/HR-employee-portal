-- ============================================================================
-- PROGETTO: HR Employee Portal (Full-Stack Portfolio Project)
-- DATABASE: MySQL 8.x
-- DESCRIZIONE: Schema relazionale a 5 tabelle per la gestione aziendale di
--              reparti, anagrafica dipendenti, monte ore (ferie/permessi),
--              richieste di assenza, timbrature e bacheca comunicazioni.
-- ============================================================================

DROP DATABASE IF EXISTS hr_employee_portal;

CREATE DATABASE hr_employee_portal 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE hr_employee_portal;

-- ----------------------------------------------------------------------------
-- 1. TABELLA REPARTI
-- Suddivisione organizzativa dell'azienda
-- ----------------------------------------------------------------------------
CREATE TABLE reparti (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    descrizione VARCHAR(255),
    sede VARCHAR(100) NOT NULL DEFAULT 'Milano'
);

-- ----------------------------------------------------------------------------
-- 2. TABELLA DIPENDENTI
-- Credenziali di accesso, anagrafica, ruolo e saldi ore ferie/permessi
-- ----------------------------------------------------------------------------
CREATE TABLE dipendenti (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matricola VARCHAR(20) NOT NULL UNIQUE,
    nome VARCHAR(100) NOT NULL,
    cognome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    ruolo VARCHAR(20) NOT NULL DEFAULT 'DIPENDENTE',
    ore_ferie_maturate DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    ore_permessi_maturati DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    data_assunzione DATE NOT NULL,
    attivo BOOLEAN NOT NULL DEFAULT TRUE,
    reparto_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_dipendente_reparto 
        FOREIGN KEY (reparto_id) REFERENCES reparti(id) 
        ON DELETE RESTRICT
);

-- ----------------------------------------------------------------------------
-- 3. TABELLA RICHIESTE_ASSENZA
-- Workflow di richiesta e approvazione ferie, permessi (ROL), malattia e SW
-- ----------------------------------------------------------------------------
CREATE TABLE richieste_assenza (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dipendente_id BIGINT NOT NULL,
    tipo_richiesta VARCHAR(30) NOT NULL,
    data_inizio DATETIME NOT NULL,
    data_fine DATETIME NOT NULL,
    ore_totali DECIMAL(5,2) NOT NULL,
    stato VARCHAR(20) NOT NULL DEFAULT 'IN_ATTESA',
    motivazione VARCHAR(500),
    note_hr VARCHAR(500),
    data_richiesta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_risposta TIMESTAMP NULL,

    CONSTRAINT fk_richiesta_dipendente 
        FOREIGN KEY (dipendente_id) REFERENCES dipendenti(id) 
        ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 4. TABELLA TIMBRATURE
-- Registro presenze giornaliere (entrata, uscita e modalità lavorativa)
-- ----------------------------------------------------------------------------
CREATE TABLE timbrature (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dipendente_id BIGINT NOT NULL,
    data_lavoro DATE NOT NULL,
    ora_entrata TIME NOT NULL,
    ora_uscita TIME NULL,
    modalita VARCHAR(30) NOT NULL DEFAULT 'UFFICIO',
    note VARCHAR(255),

    CONSTRAINT fk_timbratura_dipendente 
        FOREIGN KEY (dipendente_id) REFERENCES dipendenti(id) 
        ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 5. TABELLA COMUNICAZIONI_AZIENDALI
-- Bacheca avvisi pubblicati dal team HR visibili nella dashboard
-- ----------------------------------------------------------------------------
CREATE TABLE comunicazioni_aziendali (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    autore_id BIGINT NOT NULL,
    titolo VARCHAR(150) NOT NULL,
    contenuto TEXT NOT NULL,
    priorita VARCHAR(20) NOT NULL DEFAULT 'NORMALE',
    data_pubblicazione TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_comunicazione_autore 
        FOREIGN KEY (autore_id) REFERENCES dipendenti(id) 
        ON DELETE CASCADE
);

-- ============================================================================
-- POPOLAMENTO DATI INIZIALI (SEED DATA)
-- ============================================================================

-- 1. Reparti
INSERT INTO reparti (nome, descrizione, sede) VALUES
('Risorse Umane', 'Gestione del personale, recruiting e formazione', 'Milano'),
('IT & Sviluppo', 'Ingegneria del software, infrastruttura e sicurezza', 'Milano'),
('Marketing & Comunicazione', 'Brand strategy, campagne digitali ed eventi', 'Roma'),
('Amministrazione & Finanza', 'Contabilità, controllo di gestione e buste paga', 'Milano');

-- 2. Dipendenti (1 HR Manager + 3 Dipendenti)
INSERT INTO dipendenti (matricola, nome, cognome, email, password, ruolo, ore_ferie_maturate, ore_permessi_maturati, data_assunzione, reparto_id) VALUES
('EMP-001', 'Laura', 'Bianchi', 'laura.bianchi@azienda.it', 'admin123', 'HR_MANAGER', 72.00, 28.00, '2021-04-12', 1),
('EMP-002', 'Marco', 'Rossi', 'marco.rossi@azienda.it', 'dipendente123', 'DIPENDENTE', 48.00, 16.50, '2023-09-01', 2),
('EMP-003', 'Giulia', 'Verdi', 'giulia.verdi@azienda.it', 'dipendente123', 'DIPENDENTE', 32.00, 12.00, '2024-03-15', 3),
('EMP-004', 'Alessandro', 'Neri', 'alessandro.neri@azienda.it', 'dipendente123', 'DIPENDENTE', 64.00, 20.00, '2022-11-02', 2);

-- 3. Richieste di Assenza
INSERT INTO richieste_assenza (dipendente_id, tipo_richiesta, data_inizio, data_fine, ore_totali, stato, motivazione, note_hr, data_risposta) VALUES
(2, 'FERIE', '2026-12-23 09:00:00', '2026-12-24 18:00:00', 16.00, 'IN_ATTESA', 'Ponte festività natalizie in famiglia', NULL, NULL),
(2, 'PERMESSO_ROL', '2026-10-14 14:00:00', '2026-10-14 18:00:00', 4.00, 'APPROVATA', 'Visita medica specialistica', 'Approvato senza problemi', '2026-10-10 11:20:00'),
(3, 'SMART_WORKING', '2026-11-20 09:00:00', '2026-11-20 18:00:00', 8.00, 'APPROVATA', 'Lavoro da remoto per consegna campagna', 'Approvato', '2026-11-12 09:45:00'),
(4, 'FERIE', '2026-12-07 09:00:00', '2026-12-07 18:00:00', 8.00, 'IN_ATTESA', 'Ponte Immacolata', NULL, NULL);

-- 4. Timbrature
INSERT INTO timbrature (dipendente_id, data_lavoro, ora_entrata, ora_uscita, modalita, note) VALUES
(2, '2026-11-12', '09:02:00', '18:05:00', 'UFFICIO', NULL),
(2, '2026-11-13', '08:58:00', '18:00:00', 'SMART_WORKING', 'Sprint review team backend'),
(2, '2026-11-16', '09:00:00', NULL, 'UFFICIO', 'Turno in corso'),
(3, '2026-11-16', '09:10:00', NULL, 'UFFICIO', NULL);

-- 5. Comunicazioni Aziendali (pubblicate da Laura Bianchi, ID 1)
INSERT INTO comunicazioni_aziendali (autore_id, titolo, contenuto, priorita) VALUES
(1, 'Chiusura aziendale festività natalizie', 'Si informa tutto il personale che gli uffici resteranno chiusi dal 25 dicembre al 1 gennaio compresi. Ricordiamo di inserire eventuali richieste di ferie per i giorni ponte entro fine mese.', 'IMPORTANTE'),
(1, 'Nuova policy Smart Working 2027', 'A partire da gennaio sarà possibile richiedere fino a 8 giorni al mese di lavoro agile direttamente dalla sezione Richieste del portale HR.', 'NORMALE'),
(1, 'Manutenzione straordinaria server VPN', 'Venerdì sera dalle 20:00 alle 22:00 i servizi VPN potrebbero subire brevi interruzioni per aggiornamento di sicurezza.', 'URGENTE');