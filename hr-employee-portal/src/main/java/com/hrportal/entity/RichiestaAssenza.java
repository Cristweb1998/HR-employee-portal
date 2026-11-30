package com.hrportal.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "richieste_assenza")
public class RichiestaAssenza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "dipendente_id", nullable = false)
    private Dipendente dipendente;

    @Column(name = "tipo_richiesta", nullable = false, length = 30)
    private String tipoRichiesta;

    @Column(name = "data_inizio", nullable = false)
    private LocalDateTime dataInizio;

    @Column(name = "data_fine", nullable = false)
    private LocalDateTime dataFine;

    @Column(name = "ore_totali", nullable = false, precision = 5, scale = 2)
    private BigDecimal oreTotali;

    @Column(nullable = false, length = 20)
    private String stato = "IN_ATTESA";

    @Column(length = 500)
    private String motivazione;

    @Column(name = "note_hr", length = 500)
    private String noteHr;

    @Column(name = "data_richiesta", insertable = false, updatable = false)
    private LocalDateTime dataRichiesta;

    @Column(name = "data_risposta")
    private LocalDateTime dataRisposta;

    public Long getId() {
    	return id; 
    }
    
    public void setId(Long id) {
    	this.id = id; 
    }
    
    public Dipendente getDipendente() {
    	return dipendente; 
    }
    
    public void setDipendente(Dipendente dipendente) {
    	this.dipendente = dipendente; 
    }
    
    public String getTipoRichiesta() { 
    	return tipoRichiesta; 
    }
    
    public void setTipoRichiesta(String tipoRichiesta) {
    	this.tipoRichiesta = tipoRichiesta;    	
    }
    
    public LocalDateTime getDataInizio() { 
    	return dataInizio; 
    }
    
    public void setDataInizio(LocalDateTime dataInizio) { 
    	this.dataInizio = dataInizio;
    }
    
    public LocalDateTime getDataFine() {
    	return dataFine;
    }
    
    public void setDataFine(LocalDateTime dataFine) { 
    	this.dataFine = dataFine; 
    }
    
    public BigDecimal getOreTotali() { 
    	return oreTotali;
    }
    
    public void setOreTotali(BigDecimal oreTotali) {
    	this.oreTotali = oreTotali; 
    }
    
    public String getStato() {
    	return stato;
    }
    
    public void setStato(String stato) {
    	this.stato = stato;
    }
    
    public String getMotivazione() { 
    	return motivazione; 
    }
    
    public void setMotivazione(String motivazione) { 
    	this.motivazione = motivazione; 
    }
    public String getNoteHr() {
    	return noteHr;
    }
    
    public void setNoteHr(String noteHr) { 
    	this.noteHr = noteHr;
    }
    
    public LocalDateTime getDataRichiesta() { 
    	return dataRichiesta;
    }
    
    public void setDataRichiesta(LocalDateTime dataRichiesta) {
    	this.dataRichiesta = dataRichiesta; 
    }
    
    public LocalDateTime getDataRisposta() { 
    	return dataRisposta;
    }
    
    public void setDataRisposta(LocalDateTime dataRisposta) { 
    	this.dataRisposta = dataRisposta; 
    }
}