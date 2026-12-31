## Banque en ligne (SOA et Services Web)

Application bancaire distribuée : gestion des comptes, virements internes et interbancaires, historique et alertes. Les virements interbancaires passent par un service SOAP « hérité » (compensation), simulé par l'équipe.

| Service | Type | Rôle | Base de données |
|---|---|---|---|
| compte-service | REST | Comptes, débit, crédit, historique des opérations | `compte_db` |
| virement-service | REST | Orchestration du virement (saga), historique | `virement_db` |
| alerte-service | REST | Alertes clients (envoi simulé) | `alerte_db` |
| compensation-service | SOAP (RPC) | Virements interbancaires | `compensation_db` |

## 1. Installation

### Prérequis
- JDK 8 (conseillé)
- Eclipse IDE for Enterprise Java, avec Maven
- Apache Tomcat 8.5 ou 9 (Tomcat 10 n'est pas compatible)
- MySQL sur le port 3306, utilisateur `root` sans mot de passe (XAMPP)
- Postman

Pour un autre utilisateur ou mot de passe MySQL, modifier le fichier `src/main/resources/META-INF/persistence.xml` de chacun des quatre services.

### Étapes
1. Démarrer MySQL. Les bases et les tables sont créées automatiquement.
2. Dans Eclipse : **File > Import > Maven > Existing Maven Projects**, puis choisir le dossier `banque-soa`.
3. Sélectionner les projets, puis **Maven > Update Project**.
4. Configurer Tomcat sur le port **8081**.
5. Ajouter `compte-service`, `virement-service` et `alerte-service` au serveur Tomcat.

### Démarrage (dans cet ordre)
1. MySQL.
2. Service SOAP : clic droit sur `SOAPPublisher.java` (projet `compensation-service`) > **Run As > Java Application**. La console affiche `server running`.
3. Tomcat : **Start**.

Pour vérifier l'installation, ouvrir le WSDL et la liste des comptes (voir les URL ci-dessous).

## 2. URL des services

| Service | URL |
|---|---|
| Comptes (REST) | http://localhost:8081/compte-service/api/comptes |
| Virements (REST) | http://localhost:8081/virement-service/api/virements |
| Alertes (REST) | http://localhost:8081/alerte-service/api/alertes |
| Compensation (WSDL) | http://localhost:8888/ws/compensation?wsdl |
| Interface web | http://localhost:8081/compte-service/ |

### Comptes
| Méthode | Chemin (après `/api`) | Action | Codes |
|---|---|---|---|
| GET | `/comptes` | Liste des comptes | 200 |
| GET | `/comptes/{id}` | Détail d'un compte | 200, 404 |
| POST | `/comptes` | Créer un compte | 201, 400 |
| PUT | `/comptes/{id}` | Modifier titulaire et email | 200, 400, 404 |
| DELETE | `/comptes/{id}` | Supprimer (solde nul obligatoire) | 200, 400, 404 |
| POST | `/comptes/{id}/debit` | Débiter | 200, 400, 404 |
| POST | `/comptes/{id}/credit` | Créditer | 200, 400, 404 |
| GET | `/comptes/{id}/operations` | Historique des opérations | 200, 404 |

### Virements
| Méthode | Chemin | Action | Codes |
|---|---|---|---|
| POST | `/virements` | Effectuer un virement | 201, 400 |
| GET | `/virements?compteId={id}` | Historique d'un compte | 200 |
| GET | `/virements/{reference}` | Détail d'un virement | 200, 404 |

### Alertes
| Méthode | Chemin | Action | Codes |
|---|---|---|---|
| GET | `/alertes?compteId={id}` | Alertes d'un compte | 200 |
| POST | `/alertes` | Créer une alerte | 201, 400 |
| PUT | `/alertes/{id}/lue` | Marquer comme lue | 200, 404 |
| DELETE | `/alertes/{id}` | Supprimer une alerte | 200, 404 |

Une erreur interne renvoie le code **500**.

### Opérations SOAP
| Opération | Paramètres | Résultat |
|---|---|---|
| `executerVirement` | reference, banque, rib, montant | booléen, ou `CompteInvalideFault` / `PlafondDepasseFault` |
| `consulterStatut` | reference | `EXECUTE` ou `INCONNU` |

Règles : RIB de 20 chiffres, montant positif (3 décimales au maximum), plafond de 10000 par virement interbancaire.

## 3. Exemples

Les requêtes avec un corps utilisent l'en-tête `Content-Type: application/json`.

### Créer un compte
`POST http://localhost:8081/compte-service/api/comptes`

```json
{"titulaire": "Ali", "email": "ali@mail.tn", "solde": 500}
```

Réponse `201` :

```json
{"state": "ok", "data": {"id": 1, "titulaire": "Ali", "email": "ali@mail.tn", "solde": 500}}
```

### Débiter un compte
`POST http://localhost:8081/compte-service/api/comptes/1/debit`

```json
{"montant": 50, "reference": "OP-001"}
```

La référence est unique : la même opération envoyée deux fois n'est appliquée qu'une fois.

### Virement interne
`POST http://localhost:8081/virement-service/api/virements` (le compte 2 doit exister)

```json
{"compteSource": 1, "banque": "LOCALE", "destinataire": "2", "montant": 100}
```

### Virement interbancaire (via SOAP)

```json
{"compteSource": 1, "banque": "BIAT", "destinataire": "12345678901234567890", "montant": 200}
```

Le code `201` signifie que le virement est enregistré. Le résultat est donné par le champ `statut` :

| Statut | Signification |
|---|---|
| `CONFIRME` | Virement effectué |
| `REJETE` | Débit refusé (solde insuffisant ou compte source inexistant) |
| `ANNULE` | Envoi refusé, compte source remboursé |
| `A_TRAITER_MANUELLEMENT` | Résultat inconnu ou remboursement échoué |

### Exemple d'erreur
`GET http://localhost:8081/compte-service/api/comptes/999999` renvoie `404` :

```json
{"state": "no", "msg": "Compte introuvable : 999999"}
```

## 4. Tests

1. Démarrer tous les services.
2. Dans Postman, importer `Banque.postman_collection.json`.
3. Lancer **Run collection** en gardant l'ordre des requêtes (les premières créent les comptes utilisés ensuite).

La collection couvre les cas de succès, les erreurs 400 et 404, le solde insuffisant et les deux Faults SOAP.

## 5. Dépannage

- **Port 8081 indisponible** : si un autre port est utilisé pour Tomcat, remplacer `8081` dans `CompteClient.java`, `VirementServiceImpl.java`, la collection Postman et ce README.
- **Ancienne base avec des montants sans 3 décimales** : supprimer une fois `compte_db`, `virement_db` et `compensation_db`. Elles sont recréées au démarrage, mais les données sont perdues.
- **Virement interbancaire annulé avec « Service de compensation indisponible »** : vérifier que `SOAPPublisher` est lancé.
