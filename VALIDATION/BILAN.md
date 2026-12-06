# Validation réalisée

Java 17 (Zulu 17.0.13), Maven 3.9.9, Spring Boot 3.3.5, Spring Cloud 2023.0.3 et Newman 6.2.1 sous Linux. Chaque jalon a été compilé par `mvn clean verify`, puis ses propres JAR ont été lancés ensemble. Toutes les requêtes Newman ont été envoyées aux processus Spring Boot. Pour V5 et V6, RabbitMQ 4.0.5 avec gestion activée et Mailpit 1.22.3 ont également tourné comme processus locaux.

| Étape | Applications Java démarrées | Requêtes Newman | Assertions exécutées | Échecs dans les rapports |
|---|---:|---:|---:|---:|
| Init | 0 | 0 | 0 | — (conception) |
| V1 | 5 | 35 | 50 | 0 |
| V2 | 7 | 53 | 86 | 0 |
| V3 | 8 | 65 | 116 | 0 |
| V4 | 8 | 107 | 184 | 0 |
| V5 | 9 | 123 | 213 | 0 |
| V6 | 9 | 194 | 334 | 0 |
| **Total** | | **577** | **983** | **0** |

## Lire les preuves

Les compteurs correspondent aux passages finaux sur les sources livrées. Les essais de mise au point ont notamment révélé une adresse de découverte inaccessible et une erreur de sérialisation de relation JPA. Les sources corrigées utilisent un nom d’instance configurable et des références locales numériques protégées par des clés étrangères SQL. Les parcours ont été rejoués après correction.

Chaque dossier V1 à V6 comprend le journal Maven, des extraits du démarrage de chaque module, les rapports JSON natifs de Newman et leur transcription dans PREUVES-HTTP.txt. Le JSON conserve la requête résolue, le statut, les en-têtes, les octets de la réponse et le détail de chaque assertion. Les compteurs ci-dessus additionnent les assertions Newman, pas les phases Maven.

V2 compare des enregistrements créés dans les cinq services et lus directement puis via la Gateway. V3 et les jalons suivants lisent les deux sources du Config Server et les valeurs reçues par chaque client. V4 teste le parcours et ses refus. V5 et V6 arrêtent réellement la JVM notification avant une affectation, observent la file via l’API de gestion du courtier, redémarrent le consommateur et lisent les emails via l’API de Mailpit. La recherche utilise un destinataire fictif distinct à chaque essai.

V6 arrête puis redémarre les processus bénéficiaires et utilisateurs. Les rapports 12 à 16 conservent les réponses 503, DIRECT ou CACHE, les compteurs de tentatives, l’état des circuits et le retour en service. Le rapport 14 montre également le 429 puis le retour à 200. La collection 04 a été exécutée deux fois sur les mêmes bases V6, avec de nouveaux identifiants réellement renvoyés. Le deuxième rapport porte le suffixe « rejeu ». Les deux passages sont comptés dans la ligne V6.

## Exécution restant à confirmer sur Windows

La configuration des onze services du Compose V6 a été résolue par Docker Compose v2.33.1. La tentative de démarrage a échoué à l’accès au socket du moteur Docker dans l’environnement de livraison. L’erreur d’origine est dans outillage/compose-v6-demarrage.log. Les rapports Linux concernent les processus Java, RabbitMQ et Mailpit locaux. Le démarrage des conteneurs, leur réseau et l’exécution sous Docker Desktop sur Windows 10 restent à vérifier. La syntaxe des scripts PowerShell a été analysée sous Linux ; les interactions graphiques IntelliJ et Postman Guest sont décrites pour la VM.

Depuis PowerShell dans Tele-Care, avec Docker Desktop en marche :
```powershell
.\telecare.cmd docker 6
.\telecare.cmd test-docker 6
```
Les nouveaux rapports vont dans jalon_6/.execution/preuves-* et laissent les preuves livrées intactes.
