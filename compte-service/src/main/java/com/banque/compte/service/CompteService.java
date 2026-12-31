package com.banque.compte.service;

import java.math.BigDecimal;
import java.util.List;
import com.banque.compte.model.Compte;
import com.banque.compte.model.Operation;

public interface CompteService {
    List<Compte> getAllComptes();
    Compte getCompte(int id);
    Compte addCompte(Compte c);
    Compte updateCompte(int id, Compte c);
    void deleteCompte(int id);
    Compte operation(int id, String type, BigDecimal montant, String reference);
    List<Operation> historique(int id);
}
