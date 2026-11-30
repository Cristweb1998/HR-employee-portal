package com.hrportal.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "dipendenti")
public class Dipendente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String matricola;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String cognome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, length = 20)
    private String ruolo;

    @Column(name = "ore_ferie_maturate", nullable = false, precision = 6, scale = 2)
    private BigDecimal oreFerieMaturate;

    @Column(name = "ore_permessi_maturati", nullable = false, precision = 6, scale = 2)
    private BigDecimal orePermessiMaturati;

    @Column(name = "data_assunzione", nullable = false)
    private LocalDate dataAssunzione;

    @Column(nullable = false)
    private Boolean attivo = true;

    @ManyToOne
    @JoinColumn(name = "reparto_id", nullable = false)
    private Reparto reparto;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() {
    	return id; 
    }
    
    public void setId(Long id) {
    	this.id = id;
    }
    
    public String getMatricola() {
    	return matricola;
    }
    
    public void setMatricola(String matricola) {
    	this.matricola = matricola;
    }
    
    public String getNome() {
    	return nome; 
    }
    
    public void setNome(String nome) {
    	this.nome = nome;
    }
    
    public String getCognome() {
    	return cognome; 
    }
    
    public void setCognome(String cognome) {
    	this.cognome = cognome; 
    }
    
    public String getEmail() {
    	return email; 
    }
    
    public void setEmail(String email) { 
    	this.email = email;
    }
    
    public String getPassword() { 
    	return password; 
    }
    
    public void setPassword(String password) {
    	this.password = password;
    }
    
    public String getRuolo() { 
    	return ruolo; 
    }
    
    public void setRuolo(String ruolo) {
    	this.ruolo = ruolo;
    }
    
    public BigDecimal getOreFerieMaturate() {
    	return oreFerieMaturate; 
    }
    
    public void setOreFerieMaturate(BigDecimal oreFerieMaturate) {
    	this.oreFerieMaturate = oreFerieMaturate;
    }
    
    public BigDecimal getOrePermessiMaturati() {
    	return orePermessiMaturati; 
    }
    
    public void setOrePermessiMaturati(BigDecimal orePermessiMaturati) {
    	this.orePermessiMaturati = orePermessiMaturati; 
    }
    public LocalDate getDataAssunzione() { 
    	return dataAssunzione; 
    }
    public void setDataAssunzione(LocalDate dataAssunzione) { 
    	this.dataAssunzione = dataAssunzione;
    }
    public Boolean getAttivo() { 
    	return attivo; 
    }
    
    public void setAttivo(Boolean attivo) { 
    	this.attivo = attivo; 
    }
    public Reparto getReparto() {
    	return reparto; 
    }
    
    public void setReparto(Reparto reparto) {
    	this.reparto = reparto;
    }
    public LocalDateTime getCreatedAt() { 
    	return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) { 
    	this.createdAt = createdAt; 
    }
    
}