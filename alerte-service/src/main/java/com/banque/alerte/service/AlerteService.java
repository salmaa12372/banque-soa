package com.banque.alerte.service;

import java.util.List;
import com.banque.alerte.model.Alerte;

public interface AlerteService {
    List<Alerte> getAlertes(int compteId);
    Alerte addAlerte(Alerte a);
    boolean marquerLue(int id);
    boolean deleteAlerte(int id);
}
