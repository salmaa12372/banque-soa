package com.banque.compensation.service;

import java.math.BigDecimal;
import javax.jws.WebService;
import javax.persistence.EntityManager;
import com.banque.compensation.model.Transfert;

@WebService(endpointInterface = "com.banque.compensation.service.CompensationService")
public class CompensationServiceImpl implements CompensationService {

    private static final BigDecimal PLAFOND = new BigDecimal("10000");

    @Override
    public boolean executerVirement(String reference, String banque, String rib, BigDecimal montant)
            throws CompteInvalideFault, PlafondDepasseFault {
        if (rib == null || !rib.matches("\\d{20}")) throw new CompteInvalideFault("RIB invalide (20 chiffres)");
        if (montant == null || montant.signum() <= 0
                || montant.stripTrailingZeros().scale() > 3)
            throw new CompteInvalideFault("Montant invalide");
        if (montant.compareTo(PLAFOND) > 0) throw new PlafondDepasseFault("Plafond de 10000 depasse");
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (em.find(Transfert.class, reference) == null) {
                em.persist(new Transfert(reference, banque, rib, montant));
            }
            em.getTransaction().commit();
            return true;
        } finally { em.close(); }
    }

    @Override
    public String consulterStatut(String reference) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Transfert.class, reference) == null ? "INCONNU" : "EXECUTE";
        } finally { em.close(); }
    }
}
