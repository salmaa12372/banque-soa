package com.banque.compte.model;

import java.math.BigDecimal;
import javax.persistence.*;

@Entity
public class Compte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String titulaire;
    private String email;
    @javax.persistence.Column(precision = 19, scale = 3)
    private BigDecimal solde;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulaire() { return titulaire; }
    public void setTitulaire(String titulaire) { this.titulaire = titulaire; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public BigDecimal getSolde() { return solde; }
    public void setSolde(BigDecimal solde) { this.solde = solde; }
}
