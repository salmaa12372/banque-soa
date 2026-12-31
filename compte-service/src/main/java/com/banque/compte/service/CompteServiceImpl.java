package com.banque.compte.service;

import java.math.BigDecimal;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import com.banque.compte.model.Compte;
import com.banque.compte.model.Operation;

public class CompteServiceImpl implements CompteService {

    public List<Compte> getAllComptes() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Compte c", Compte.class).getResultList();
        } finally { em.close(); }
    }

    public Compte getCompte(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return trouver(em, id, LockModeType.NONE);
        } finally { em.close(); }
    }

    public Compte addCompte(Compte c) {
        verifier(c);
        if (c.getSolde() == null) c.setSolde(BigDecimal.ZERO);
        if (c.getSolde().signum() < 0 || c.getSolde().stripTrailingZeros().scale() > 3) throw new ServiceException(400, "Solde initial invalide");
        c.setId(0);
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(c);
            em.getTransaction().commit();
            return c;
        } finally { fermer(em); }
    }

    // Le solde ne change que par debit / credit
    public Compte updateCompte(int id, Compte c) {
        verifier(c);
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Compte existant = trouver(em, id, LockModeType.PESSIMISTIC_WRITE);
            existant.setTitulaire(c.getTitulaire());
            existant.setEmail(c.getEmail());
            em.getTransaction().commit();
            return existant;
        } finally { fermer(em); }
    }

    public void deleteCompte(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Compte c = trouver(em, id, LockModeType.PESSIMISTIC_WRITE);
            if (c.getSolde().signum() != 0) throw new ServiceException(400, "Le solde doit etre nul");
            em.remove(c);
            em.getTransaction().commit();
        } finally { fermer(em); }
    }

    public Compte operation(int id, String type, BigDecimal montant, String reference) {
        if (montant == null || montant.signum() <= 0 || montant.stripTrailingZeros().scale() > 3 || reference == null || reference.isEmpty())
            throw new ServiceException(400, "montant (> 0) et reference obligatoires");
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Compte c = trouver(em, id, LockModeType.PESSIMISTIC_WRITE);
            // Idempotence : une meme reference n'est appliquee qu'une fois
            Long deja = em.createQuery("SELECT COUNT(o) FROM Operation o WHERE o.reference = :r", Long.class)
                    .setParameter("r", reference).getSingleResult();
            if (deja == 0) {
                BigDecimal solde = "DEBIT".equals(type) ? c.getSolde().subtract(montant) : c.getSolde().add(montant);
                if (solde.signum() < 0) throw new ServiceException(400, "Solde insuffisant");
                c.setSolde(solde);
                em.persist(new Operation(reference, id, type, montant));
            }
            em.getTransaction().commit();
            return c;
        } finally { fermer(em); }
    }

    public List<Operation> historique(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            trouver(em, id, LockModeType.NONE);
            return em.createQuery("SELECT o FROM Operation o WHERE o.compteId = :id ORDER BY o.id DESC", Operation.class)
                    .setParameter("id", id).getResultList();
        } finally { em.close(); }
    }

    private Compte trouver(EntityManager em, int id, LockModeType lock) {
        Compte c = em.find(Compte.class, id, lock);
        if (c == null) throw new ServiceException(404, "Compte introuvable : " + id);
        return c;
    }

    private void verifier(Compte c) {
        if (c == null || c.getTitulaire() == null || c.getTitulaire().trim().isEmpty()
                || c.getEmail() == null || !c.getEmail().contains("@"))
            throw new ServiceException(400, "titulaire et email valides obligatoires");
    }

    private void fermer(EntityManager em) {
        if (em.getTransaction().isActive()) em.getTransaction().rollback();
        em.close();
    }
}
