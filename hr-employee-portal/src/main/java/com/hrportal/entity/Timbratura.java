package com.hrportal.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "timbrature")
public class Timbratura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "dipendente_id", nullable = false)
    private Dipendente dipendente;

    @Column(name = "data_lavoro", nullable = false)
    private LocalDate dataLavoro;

    @Column(name = "ora_entrata", nullable = false)
    private LocalTime oraEntrata;

    @Column(name = "ora_uscita")
    private LocalTime oraUscita;

    @Column(nullable = false, length = 30)
    private String modalita = "UFFICIO";

    @Column(length = 255)
    private String note;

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
    public LocalDate getDataLavoro() {
    	return dataLavoro; 
    }
    
    public void setDataLavoro(LocalDate dataLavoro) { 
    	this.dataLavoro = dataLavoro;
    }
    
    public LocalTime getOraEntrata() {
    	return oraEntrata; 
    }
    
    public void setOraEntrata(LocalTime oraEntrata) {
    	this.oraEntrata = oraEntrata; 
    }
    
    public LocalTime getOraUscita() {
    	return oraUscita; 
    }
    
    public void setOraUscita(LocalTime oraUscita) { 
    	this.oraUscita = oraUscita; 
    }
    
    public String getModalita() {
    	return modalita; 
    }
    
    public void setModalita(String modalita) {
    	this.modalita = modalita; 
    }
    
    public String getNote() { 
    	return note; 
    }
    
    public void setNote(String note) { 
    	this.note = note;
    }
}