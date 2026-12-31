# Banque en ligne (SOA et Services Web)

## Prérequis
JDK 8 (conseillé), Eclipse (Java EE) avec Maven, Tomcat 8.5 ou 9 (pas 10), MySQL (XAMPP, root sans mot de passe), Postman.

## Installation
1. Démarrer MySQL. Les bases et les tables sont créées automatiquement.
2. Eclipse : File > Import > Maven > Existing Maven Projects > dossier banque-soa.
3. Maven > Update Project.
4. Configurer Tomcat sur le port 8081 et y ajouter compte-service, virement-service et alerte-service (sans démarrer).

## Démarrage (dans cet ordre)
1. MySQL.
2. compensation-service : SOAPPublisher > Run As > Java Application.
3. Tomcat (port 8081) : Start.

Retour au port 8080 : arrêter d'abord le listener Oracle qui l'occupe, puis remplacer 8081 par 8080 dans CompteClient.java, VirementServiceImpl.java, la collection Postman et ce README.

## URL des services
| Service | URL |
|---|---|
| Comptes (REST) | http://localhost:8081/compte-service/api/comptes |
| Virements (REST) | http://localhost:8081/virement-service/api/virements |
| Alertes (REST) | http://localhost:8081/alerte-service/api/alertes |
| Compensation (SOAP) | http://localhost:8888/ws/compensation?wsdl |

## Exemple
POST /virements
    {"compteSource": 1, "banque": "LOCALE", "destinataire": "2", "montant": 100}
Pour un virement externe : "banque": "BIAT", "destinataire": RIB de 20 chiffres.

## Tests
Importer Banque.postman_collection.json puis Run collection (dans l'ordre).

## Interface web
http://localhost:8081/compte-service/

Apres la mise a jour des montants (3 decimales), supprimer une fois les bases compte_db, virement_db et compensation_db (elles sont recreees au demarrage).
