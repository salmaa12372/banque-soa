package com.banque.compte.model;

import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Entity
public class Operation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true)
    private String reference;
    private int compteId;
    private String type;
    @javax.persistence.Column(precision = 19, scale = 3)
    private BigDecimal montant;
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateOperation = new Date();

    public Operation() { }
    public Operation(String reference, int compteId, String type, BigDecimal montant) {
        this.reference = reference;
        this.compteId = compteId;
        this.type = type;
        this.montant = montant;
    }

    public int getId() { return id; }
    public String getReference() { return reference; }
    public int getCompteId() { return compteId; }
    public String getType() { return type; }
    public BigDecimal getMontant() { return montant; }
    public Date getDateOperation() { return dateOperation; }
}
