package com.example.demo.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "struttura")
public class Struttura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String localita;

    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(nullable = false)
    private Integer fascia;

    @Column(length = 500)
    private String servizi;

    // lato 1 della relazione 1:N: la foreign key sta nell'Appartamento
    @OneToMany(mappedBy = "struttura", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appartamento> appartamenti = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocalita() {
        return localita;
    }

    public void setLocalita(String localita) {
        this.localita = localita;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Integer getFascia() {
        return fascia;
    }

    public void setFascia(Integer fascia) {
        this.fascia = fascia;
    }

    public String getServizi() {
        return servizi;
    }

    public void setServizi(String servizi) {
        this.servizi = servizi;
    }

    public List<Appartamento> getAppartamenti() {
        return appartamenti;
    }
}
