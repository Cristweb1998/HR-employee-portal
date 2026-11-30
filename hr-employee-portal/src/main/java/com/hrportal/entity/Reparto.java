package com.hrportal.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "reparti")
public class Reparto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @Column(length = 255)
    private String descrizione;

    @Column(nullable = false, length = 100)
    private String sede;

    public Long getId() {
     return id;
    }
    
    public void setId(Long id) {   	
      this.id = id;    
     }
    
    public String getNome() {  
     return nome;  
    }
    
    public void setNome(String nome) {
     this.nome = nome; 
    }
    
    
    public String getDescrizione() {
    	return descrizione;
    }
    
    public void setDescrizione(String descrizione) {
    	this.descrizione = descrizione;
  	}
    
    public String getSede() { 
    	return sede; 
    }
    
    public void setSede(String sede) { 
    	this.sede = sede;
    }
}