package com.banque.virement.service;

// Refus certain : l'operation n'a pas ete appliquee
public class RefusException extends Exception {
    public RefusException(String message) { super(message); }
}
