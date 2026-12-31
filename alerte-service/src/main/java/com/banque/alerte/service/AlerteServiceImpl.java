package com.banque.alerte.service;

import java.util.List;
import javax.persistence.EntityManager;
import com.banque.alerte.model.Alerte;

public class AlerteServiceImpl implements AlerteService {

    public List<Alerte> getAlertes(int compteId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT a FROM Alerte a WHERE :c = 0 OR a.compteId = :c", Alerte.class)
                    .setParameter("c", compteId).getResultList();
        } finally { em.close(); }
    }

    public Alerte addAlerte(Alerte a) {
        a.setId(0);
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(a);
            em.getTransaction().commit();
            // Envoi simule au client
            System.out.println("[ALERTE] compte " + a.getCompteId() + " : " + a.getMessage());
            return a;
        } finally { em.close(); }
    }

    public boolean marquerLue(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Alerte a = em.find(Alerte.class, id);
            if (a != null) a.setLue(true);
            em.getTransaction().commit();
            return a != null;
        } finally { em.close(); }
    }

    public boolean deleteAlerte(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Alerte a = em.find(Alerte.class, id);
            if (a != null) em.remove(a);
            em.getTransaction().commit();
            return a != null;
        } finally { em.close(); }
    }
}
