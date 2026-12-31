package com.banque.virement.service;

import java.util.List;
import com.banque.virement.model.Virement;

public interface VirementService {
    Virement effectuer(Virement v);
    Virement getVirement(String reference);
    List<Virement> historique(int compteSource);
}
