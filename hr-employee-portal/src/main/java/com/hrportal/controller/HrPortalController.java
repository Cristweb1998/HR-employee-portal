


package com.hrportal.controller;

import com.hrportal.entity.*;
import com.hrportal.service.HrPortalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HrPortalController {

    private final HrPortalService service;

    public HrPortalController(HrPortalService service) {
        this.service = service;
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            Dipendente dip = service.login(body.get("email"), body.get("password"));
            return ResponseEntity.ok(dip);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("errore", e.getMessage()));
        }
    }

    // RIEPILOGO SALDI FERIE / PERMESSI DIPENDENTE
    @GetMapping("/dipendenti/{id}/riepilogo")
    public ResponseEntity<?> getRiepilogo(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getRiepilogoDipendente(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("errore", e.getMessage()));
        }
    }

    // ELENCO DIPENDENTI E REPARTI
    @GetMapping("/dipendenti")
    public List<Dipendente> getDipendenti() {
        return service.getTuttiDipendenti();
    }

    @GetMapping("/reparti")
    public List<Reparto> getReparti() {
        return service.getTuttiReparti();
    }

    // RICHIESTE ASSENZA
    @GetMapping("/richieste")
    public List<RichiestaAssenza> getTutteRichieste() {
        return service.getTutteLeRichieste();
    }

    @GetMapping("/dipendenti/{id}/richieste")
    public List<RichiestaAssenza> getRichiesteDipendente(@PathVariable Long id) {
        return service.getRichiesteDipendente(id);
    }

    @PostMapping("/dipendenti/{id}/richieste")
    public ResponseEntity<?> creaRichiesta(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            RichiestaAssenza creata = service.creaRichiesta(
                    id,
                    body.get("tipoRichiesta").toString(),
                    LocalDateTime.parse(body.get("dataInizio").toString()),
                    LocalDateTime.parse(body.get("dataFine").toString()),
                    new BigDecimal(body.get("oreTotali").toString()),
                    body.get("motivazione") != null ? body.get("motivazione").toString() : ""
            );
            return ResponseEntity.ok(creata);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("errore", e.getMessage()));
        }
    }

    @PutMapping("/richieste/{id}/valuta")
    public ResponseEntity<?> valutaRichiesta(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            RichiestaAssenza aggiornata = service.valutaRichiesta(
                    id,
                    body.get("stato"),
                    body.get("noteHr")
            );
            return ResponseEntity.ok(aggiornata);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("errore", e.getMessage()));
        }
    }

 // TIMBRATURE
    @SuppressWarnings("rawtypes")
    @GetMapping("/dipendenti/{id}/timbrature")
    public List getTimbrature(@PathVariable Long id) {
        return service.getTimbratureConOre(id);
    }

    @PostMapping("/dipendenti/{id}/timbrature/entrata")
    public ResponseEntity<?> timbraEntrata(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.timbraEntrata(id, body.get("modalita"), body.get("note")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("errore", e.getMessage()));
        }
    }

    @PutMapping("/timbrature/{id}/uscita")
    public ResponseEntity<?> timbraUscita(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.timbraUscita(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("errore", e.getMessage()));
        }
    }

    // COMUNICAZIONI AZIENDALI
    @GetMapping("/comunicazioni")
    public List<ComunicazioneAziendale> getComunicazioni() {
        return service.getComunicazioni();
    }

    @PostMapping("/comunicazioni")
    public ResponseEntity<?> pubblicaComunicazione(@RequestBody Map<String, Object> body) {
        try {
            Long autoreId = Long.valueOf(body.get("autoreId").toString());
            return ResponseEntity.ok(service.pubblicaComunicazione(
                    autoreId,
                    body.get("titolo").toString(),
                    body.get("contenuto").toString(),
                    body.get("priorita") != null ? body.get("priorita").toString() : "NORMALE"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("errore", e.getMessage()));
        }
    }
}