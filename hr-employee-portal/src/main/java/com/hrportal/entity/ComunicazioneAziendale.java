package com.hrportal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comunicazioni_aziendali")
public class ComunicazioneAziendale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "autore_id", nullable = false)
    private Dipendente autore;

    @Column(nullable = false, length = 150)
    private String titolo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenuto;

    @Column(nullable = false, length = 20)
    private String priorita = "NORMALE";

    @Column(name = "data_pubblicazione", insertable = false, updatable = false)
    private LocalDateTime dataPubblicazione;

    public Long getId() { 
    	return id;
    }
    
    public void setId(Long id) { 
    	this.id = id; 
    }
    
    public Dipendente getAutore() {
    	return autore; 
    }
    
    public void setAutore(Dipendente autore) {
    	this.autore = autore;
    }
    
    public String getTitolo() {
    	return titolo; 
    }
    
    public void setTitolo(String titolo) { 
    	this.titolo = titolo;
    }
    
    public String getContenuto() {
    	return contenuto; 
    }
    
    public void setContenuto(String contenuto) {
    	this.contenuto = contenuto;
    }
    
    public String getPriorita() {
    	return priorita;
    }
    
    public void setPriorita(String priorita) { 
    	this.priorita = priorita;
    }
    
    public LocalDateTime getDataPubblicazione() {
    	return dataPubblicazione;
    }
    
    public void setDataPubblicazione(LocalDateTime dataPubblicazione) { 
    	this.dataPubblicazione = dataPubblicazione;
    }
}