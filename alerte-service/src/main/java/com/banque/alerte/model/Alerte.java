package com.banque.alerte.model;

import javax.persistence.*;

@Entity
public class Alerte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int compteId;
    private String message;
    private boolean lue;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCompteId() { return compteId; }
    public void setCompteId(int compteId) { this.compteId = compteId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isLue() { return lue; }
    public void setLue(boolean lue) { this.lue = lue; }
}
