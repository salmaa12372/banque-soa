package com.banque.compensation.model;

import java.math.BigDecimal;
import javax.persistence.*;

@Entity
public class Transfert {
    @Id
    private String reference;
    private String banque;
    private String rib;
    @javax.persistence.Column(precision = 19, scale = 3)
    private BigDecimal montant;

    public Transfert() { }
    public Transfert(String reference, String banque, String rib, BigDecimal montant) {
        this.reference = reference;
        this.banque = banque;
        this.rib = rib;
        this.montant = montant;
    }
}
