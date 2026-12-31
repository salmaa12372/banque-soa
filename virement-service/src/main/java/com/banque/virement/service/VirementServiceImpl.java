package com.banque.virement.service;

import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.UUID;
import javax.persistence.EntityManager;
import com.banque.virement.model.Virement;

public class VirementServiceImpl implements VirementService {

    private final CompteClient comptes = new CompteClient();
    private final CompensationClient compensation = new CompensationClient();

    // Saga orchestree
    public Virement effectuer(Virement v) {
        v.setReference(UUID.randomUUID().toString());
        v.setStatut("EN_ATTENTE");
        v.setMotif(null);
        sauver(v);
        String source = String.valueOf(v.getCompteSource());

        // Etape 1 : debit
        try {
            comptes.mouvement(source, "debit", v.getMontant(), v.getReference() + "-D");
        } catch (RefusException e) {
            return terminer(v, "REJETE", e.getMessage());
        } catch (RuntimeException e) {
            return terminer(v, "A_TRAITER_MANUELLEMENT", "Debit au resultat inconnu");
        }

        // Etape 2 : credit interne (REST) ou compensation externe (SOAP)
        try {
            if ("LOCALE".equalsIgnoreCase(v.getBanque())) {
                comptes.mouvement(v.getDestinataire(), "credit", v.getMontant(), v.getReference() + "-C");
            } else {
                compensation.executer(v.getReference(), v.getBanque(), v.getDestinataire(), v.getMontant());
            }
        } catch (RefusException e) {
            return annuler(v, source, e.getMessage());
        } catch (RuntimeException e) {
            // Ne pas rembourser si l'argent est peut-etre deja parti
            return terminer(v, "A_TRAITER_MANUELLEMENT", "Envoi au resultat inconnu");
        }
        return terminer(v, "CONFIRME", null);
    }

    // Compensation : rembourser le compte source
    private Virement annuler(Virement v, String source, String motif) {
        try {
            comptes.mouvement(source, "credit", v.getMontant(), v.getReference() + "-A");
            return terminer(v, "ANNULE", motif);
        } catch (Exception e) {
            return terminer(v, "A_TRAITER_MANUELLEMENT", "Remboursement echoue : " + motif);
        }
    }

    private Virement terminer(Virement v, String statut, String motif) {
        v.setStatut(statut);
        v.setMotif(motif);
        sauver(v);
        alerter(v);
        return v;
    }

    // L'echec d'une alerte ne doit pas annuler le virement
    private void alerter(Virement v) {
        try {
            String json = "{\"compteId\":" + v.getCompteSource() + ",\"message\":\"Virement de "
                    + v.getMontant().toPlainString() + " : " + v.getStatut() + "\"}";
            HttpURLConnection c = (HttpURLConnection) new URL("http://localhost:8081/alerte-service/api/alertes").openConnection();
            c.setConnectTimeout(2000);
            c.setReadTimeout(2000);
            c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type", "application/json");
            c.setDoOutput(true);
            c.getOutputStream().write(json.getBytes("UTF-8"));
            c.getResponseCode();
        } catch (Exception e) {
            System.out.println("Alerte non envoyee : " + e.getMessage());
        }
    }

    private void sauver(Virement v) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(v);
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    public Virement getVirement(String reference) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Virement.class, reference);
        } finally { em.close(); }
    }

    public List<Virement> historique(int compteSource) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT v FROM Virement v WHERE :c = 0 OR v.compteSource = :c", Virement.class)
                    .setParameter("c", compteSource).getResultList();
        } finally { em.close(); }
    }
}
