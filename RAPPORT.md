# Rapport : Banque en ligne

## 1. Sujet et fonctionnalités
Gestion des comptes, virements internes et interbancaires, historique, alertes.
La banque délègue les virements interbancaires à un service SOAP hérité (compensation), simulé par l'équipe.

## 2. Services
| Service | Type | Rôle | Base |
|---|---|---|---|
| compte-service | REST | CRUD comptes, débit, crédit, historique des opérations | compte_db |
| virement-service | REST | Orchestration de la saga, historique des virements | virement_db |
| alerte-service | REST | Alertes aux clients (envoi simulé) | alerte_db |
| compensation-service | SOAP (RPC) | executerVirement, consulterStatut, CompteInvalideFault, PlafondDepasseFault | compensation_db |

## 3. Architecture
```mermaid
flowchart LR
    C[Client / Postman] --> V[virement-service]
    C --> A[compte-service]
    C --> N[alerte-service]
    V -->|REST| A
    V -->|SOAP| S[compensation-service]
    V -->|REST| N
    A --- D1[(compte_db)]
    V --- D2[(virement_db)]
    N --- D3[(alerte_db)]
    S --- D4[(compensation_db)]
```

## 4. Flux critique : virement
```mermaid
sequenceDiagram
    participant C as Client
    participant V as virement
    participant A as compte
    participant S as compensation (SOAP)
    participant N as alerte
    C->>V: POST /virements
    V->>V: EN_ATTENTE
    V->>A: débit
    alt débit refusé
        V->>V: REJETE
    else débit inconnu (timeout)
        V->>V: A_TRAITER_MANUELLEMENT
    else débit accepté
        alt interne
            V->>A: crédit destinataire
        else externe
            V->>S: executerVirement
        end
        alt succès
            V->>V: CONFIRME
        else refus ou Fault
            V->>A: recrédit source
            V->>V: ANNULE (ou manuel si le recrédit échoue)
        else résultat inconnu
            V->>V: A_TRAITER_MANUELLEMENT
        end
    end
    V->>N: alerte
    V-->>C: 201 + statut
```
En externe, en cas de timeout, consulterStatut est appelé avant de conclure.
La référence unique de chaque opération évite d'appliquer deux fois un débit ou un crédit.

## 5. Choix techniques et limites
JPA/Hibernate (au lieu du JDBC du TP2), Jersey 1.x (TP3), JAX-WS Endpoint (TP1).
Pas d'authentification.

## 6. Répartition du travail
| Membre | Parties |
|---|---|
| Salma | compte-service, compensation-service |
| Arij | virement-service, alerte-service, tests |
