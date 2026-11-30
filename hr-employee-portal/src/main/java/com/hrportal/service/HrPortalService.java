package com.hrportal.service;

import com.hrportal.entity.*;
import com.hrportal.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class HrPortalService {

    private final DipendenteRepository dipendenteRepo;
    private final RichiestaAssenzaRepository richiestaRepo;
    private final TimbraturaRepository timbraturaRepo;
    private final ComunicazioneAziendaleRepository comunicazioneRepo;
    private final RepartoRepository repartoRepo;

    public HrPortalService(DipendenteRepository dipendenteRepo,
                           RichiestaAssenzaRepository richiestaRepo,
                           TimbraturaRepository timbraturaRepo,
                           ComunicazioneAziendaleRepository comunicazioneRepo,
                           RepartoRepository repartoRepo) {
        this.dipendenteRepo = dipendenteRepo;
        this.richiestaRepo = richiestaRepo;
        this.timbraturaRepo = timbraturaRepo;
        this.comunicazioneRepo = comunicazioneRepo;
        this.repartoRepo = repartoRepo;
    }

    // 1. LOGIN
    public Dipendente login(String email, String password) {
        return dipendenteRepo.findByEmailAndPassword(email, password)
                .filter(Dipendente::getAttivo)
                .orElseThrow(() -> new RuntimeException("Credenziali non valide o account disattivato"));
    }

    // 2. DASHBOARD & CALCOLO SALDI (Maturati, Usati, Residui)
    public Map<String, Object> getRiepilogoDipendente(Long dipendenteId) {
        Dipendente dip = dipendenteRepo.findById(dipendenteId)
                .orElseThrow(() -> new RuntimeException("Dipendente non trovato"));

        List<RichiestaAssenza> richieste = richiestaRepo.findByDipendenteIdOrderByDataRichiestaDesc(dipendenteId);

        BigDecimal ferieUsate = BigDecimal.ZERO;
        BigDecimal permessiUsati = BigDecimal.ZERO;

        for (RichiestaAssenza r : richieste) {
            if ("APPROVATA".equalsIgnoreCase(r.getStato())) {
                String tipo = r.getTipoRichiesta();
                if ("FERIE".equalsIgnoreCase(tipo)) {
                    ferieUsate = ferieUsate.add(r.getOreTotali());
                } else if ("PERMESSO_ROL".equalsIgnoreCase(tipo) || "PERMESSO".equalsIgnoreCase(tipo)) {
                    permessiUsati = permessiUsati.add(r.getOreTotali());
                }
            }
        }

        BigDecimal ferieResidue = dip.getOreFerieMaturate().subtract(ferieUsate);
        BigDecimal permessiResidui = dip.getOrePermessiMaturati().subtract(permessiUsati);

        long mesiAnzianita = ChronoUnit.MONTHS.between(dip.getDataAssunzione(), LocalDate.now());

        Map<String, Object> riepilogo = new LinkedHashMap<>();
        riepilogo.put("dipendente", dip);
        riepilogo.put("mesiAnzianita", Math.max(mesiAnzianita, 0));
        riepilogo.put("oreFerieMaturate", dip.getOreFerieMaturate());
        riepilogo.put("oreFerieUsate", ferieUsate);
        riepilogo.put("oreFerieResidue", ferieResidue);
        riepilogo.put("orePermessiMaturati", dip.getOrePermessiMaturati());
        riepilogo.put("orePermessiUsati", permessiUsati);
        riepilogo.put("orePermessiResidui", permessiResidui);
        return riepilogo;
    }

    // 3. INVIO NUOVA RICHIESTA ASSENZA (con verifica saldo disponibile)
    @Transactional
    public RichiestaAssenza creaRichiesta(Long dipendenteId, String tipoRichiesta,
                                          LocalDateTime dataInizio, LocalDateTime dataFine,
                                          BigDecimal oreTotali, String motivazione) {
        if (dataFine.isBefore(dataInizio)) {
            throw new RuntimeException("La data di fine non può essere precedente alla data di inizio");
        }

        Map<String, Object> saldo = getRiepilogoDipendente(dipendenteId);
        Dipendente dip = (Dipendente) saldo.get("dipendente");

        if ("FERIE".equalsIgnoreCase(tipoRichiesta)) {
            BigDecimal residue = (BigDecimal) saldo.get("oreFerieResidue");
            if (oreTotali.compareTo(residue) > 0) {
                throw new RuntimeException("Ore ferie insufficienti (disponibili: " + residue + "h)");
            }
        } else if ("PERMESSO_ROL".equalsIgnoreCase(tipoRichiesta) || "PERMESSO".equalsIgnoreCase(tipoRichiesta)) {
            BigDecimal residui = (BigDecimal) saldo.get("orePermessiResidui");
            if (oreTotali.compareTo(residui) > 0) {
                throw new RuntimeException("Ore permesso/ROL insufficienti (disponibili: " + residui + "h)");
            }
        }

        RichiestaAssenza nuova = new RichiestaAssenza();
        nuova.setDipendente(dip);
        nuova.setTipoRichiesta(tipoRichiesta != null ? tipoRichiesta.toUpperCase() : "FERIE");
        nuova.setDataInizio(dataInizio);
        nuova.setDataFine(dataFine);
        nuova.setOreTotali(oreTotali);
        nuova.setMotivazione(motivazione);
        nuova.setStato("IN_ATTESA");

        return richiestaRepo.save(nuova);
    }

    // 4. APPROVAZIONE O RIFIUTO RICHIESTA (Lato HR / Manager)
    @Transactional
    public RichiestaAssenza valutaRichiesta(Long richiestaId, String nuovoStato, String noteHr) {
        RichiestaAssenza richiesta = richiestaRepo.findById(richiestaId)
                .orElseThrow(() -> new RuntimeException("Richiesta non trovata"));

        richiesta.setStato(nuovoStato.toUpperCase());
        richiesta.setNoteHr(noteHr);
        richiesta.setDataRisposta(LocalDateTime.now());
        return richiestaRepo.save(richiesta);
    }

    // 5. TIMBRATURE ENTRATA / USCITA E CALCOLO ORE LAVORATE
    @Transactional
    public Timbratura timbraEntrata(Long dipendenteId, String modalita, String note) {
        Dipendente dip = dipendenteRepo.findById(dipendenteId)
                .orElseThrow(() -> new RuntimeException("Dipendente non trovato"));

        Timbratura t = new Timbratura();
        t.setDipendente(dip);
        t.setDataLavoro(LocalDate.now());
        t.setOraEntrata(LocalTime.now().truncatedTo(ChronoUnit.SECONDS));
        t.setModalita(modalita != null ? modalita.toUpperCase() : "UFFICIO");
        t.setNote(note);
        return timbraturaRepo.save(t);
    }

    @Transactional
    public Timbratura timbraUscita(Long timbraturaId) {
        Timbratura t = timbraturaRepo.findById(timbraturaId)
                .orElseThrow(() -> new RuntimeException("Timbratura non trovata"));
        t.setOraUscita(LocalTime.now().truncatedTo(ChronoUnit.SECONDS));
        return timbraturaRepo.save(t);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public List getTimbratureConOre(Long dipendenteId) {
        List<Timbratura> lista = timbraturaRepo.findByDipendenteIdOrderByDataLavoroDescOraEntrataDesc(dipendenteId);
        List risultato = new ArrayList<>();

        for (Timbratura t : lista) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("timbratura", t);
            if (t.getOraUscita() != null) {
                LocalDateTime inizio = LocalDateTime.of(t.getDataLavoro(), t.getOraEntrata());
                LocalDate dataFineGiorno = t.getOraUscita().isBefore(t.getOraEntrata())
                        ? t.getDataLavoro().plusDays(1)
                        : t.getDataLavoro();
                LocalDateTime fine = LocalDateTime.of(dataFineGiorno, t.getOraUscita());

                long minuti = Duration.between(inizio, fine).toMinutes();
                BigDecimal ore = BigDecimal.valueOf(minuti)
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                item.put("oreLavorate", ore);
            } else {
                item.put("oreLavorate", null);
            }
            risultato.add(item);
        }
        return risultato;
    }

    // 6. METODI DI LETTURA GENERALI E BACHECA
    public List<RichiestaAssenza> getRichiesteDipendente(Long dipendenteId) {
        return richiestaRepo.findByDipendenteIdOrderByDataRichiestaDesc(dipendenteId);
    }

    public List<RichiestaAssenza> getTutteLeRichieste() {
        return richiestaRepo.findAllByOrderByDataRichiestaDesc();
    }

    public List<Dipendente> getTuttiDipendenti() {
        return dipendenteRepo.findAll();
    }

    public List<Reparto> getTuttiReparti() {
        return repartoRepo.findAll();
    }

    public List<ComunicazioneAziendale> getComunicazioni() {
        return comunicazioneRepo.findAllByOrderByDataPubblicazioneDesc();
    }

    @Transactional
    public ComunicazioneAziendale pubblicaComunicazione(Long autoreId, String titolo, String contenuto, String priorita) {
        Dipendente autore = dipendenteRepo.findById(autoreId)
                .orElseThrow(() -> new RuntimeException("Autore non trovato"));

        ComunicazioneAziendale c = new ComunicazioneAziendale();
        c.setAutore(autore);
        c.setTitolo(titolo);
        c.setContenuto(contenuto);
        c.setPriorita(priorita != null ? priorita.toUpperCase() : "NORMALE");
        return comunicazioneRepo.save(c);
    }
}