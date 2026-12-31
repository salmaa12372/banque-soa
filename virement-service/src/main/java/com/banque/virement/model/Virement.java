package com.banque.virement.model;

import java.math.BigDecimal;
import javax.persistence.*;

@Entity
public class Virement {
    @Id
    private String reference;
    private int compteSource;
    private String banque;
    private String destinataire;
    @javax.persistence.Column(precision = 19, scale = 3)
    private BigDecimal montant;
    private String statut;
    private String motif;

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public int getCompteSource() { return compteSource; }
    public void setCompteSource(int compteSource) { this.compteSource = compteSource; }
    public String getBanque() { return banque; }
    public void setBanque(String banque) { this.banque = banque; }
    public String getDestinataire() { return destinataire; }
    public void setDestinataire(String destinataire) { this.destinataire = destinataire; }
    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
}
