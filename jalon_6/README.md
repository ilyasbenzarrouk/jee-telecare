# V6 · Résilience et limitation de débit

Deux essais maximum, timeout de connexion de 1,2 s et de lecture de 2,5 s. Un circuit par cible ouvre à partir de 3 appels observés et 60 % d’échecs. Un essai en demi-ouverture est permis après 6 s. Un échec de vérification renvoie 503. Le dernier dossier lu avec succès peut être servi depuis Caffeine pendant 10 minutes.

## Ouvrir et lancer

Extraire le ZIP. Dans IntelliJ IDEA, ouvrir le **pom.xml de ce dossier** comme projet Maven, choisir le JDK 17 et attendre la synchronisation. Dans PowerShell, depuis ce même dossier :

```powershell
.\telecare.cmd diagnostic
.\telecare.cmd start
.\telecare.cmd test
.\telecare.cmd stop
```

Le lanceur compile les JAR manquants. Après une modification Java, arrêter le jalon puis exécuter `.\telecare.cmd build` avant de relancer. Les preuves de votre exécution vont dans `.execution/preuves-.../`. La commande `mvn clean verify` compile et empaquette tous les modules. Les tests HTTP sont exécutés séparément avec Newman.

## Lancer une seule application

Ouvrir `src/main/java/fr/telecare/<package>/Application.java` dans le module choisi, puis cliquer sur le triangle vert de la méthode `main`. Conserver les consoles des services lancés. Même résultat depuis un terminal avec `.\telecare.cmd build`, puis une commande `.\telecare.cmd one NOM-DU-MODULE` par application.

Au préalable, exécuter `.\telecare.cmd infra` pour RabbitMQ et Mailpit. Pour tout lancer dans Docker Desktop, exécuter `.\telecare.cmd docker`, puis `.\telecare.cmd test-docker`. Arrêter cette exécution avec `.\telecare.cmd stop-docker`.

| Ordre proposé | Module | Port |
|---:|---|---:|
| 1 | config-server | 8888 |
| 2 | eureka-server | 8761 |
| 3 | service-beneficiaires | 8082 |
| 4 | service-utilisateurs | 8081 |
| 5 | service-astreintes | 8086 |
| 6 | service-alertes | 8083 |
| 7 | service-interventions | 8084 |
| 8 | api-gateway | 8090 |
| 9 | service-notification | 8085 |

## Vérification

Ouvrir http://localhost:8090/api/beneficiaries. Le statut 200 et un tableau JSON confirment que la route métier répond. Un tableau vide est normal avant la première création. Avec Newman, suivre les dossiers suivants dans l’ordre. Les tests créent leurs données et conservent les identifiants retournés.

- `postman/01-crud.json`
- `postman/02-routes.json`
- `postman/03-config.json`
- `postman/04-parcours.json`
- `postman/05-emails.json`
- `postman/10-file-arretee.json`
- `postman/11-file-reprise.json`
- `postman/12-cache-preparation.json`
- `postman/13-panne.json`
- `postman/14-retour-quota.json`
- `postman/15-panne-assistants.json`
- `postman/16-retour-assistants.json`

Le dossier config-repo est suivi par Git. Au démarrage, Config Server initialise ou met à jour son dépôt Git local. Pour lancer depuis un répertoire de travail personnalisé dans IntelliJ, définir TELE_CONFIG_DIR sur le chemin absolu de ce dossier. Ouvrir http://localhost:8888/service-alertes/default puis http://localhost:8083/preuve/config.

## Cohérence des écritures

POST /api/alerts et POST /api/interventions demandent Idempotency-Key. La clé et le condensat SHA-256 du DTO sont enregistrés dans la même transaction que la création. Même contenu et même clé renvoient le même ID. Un contenu différent avec la même clé donne 409. Un contrôle distant ayant échoué laisse la clé disponible. Un brouillon d’intervention rend les opérations PUT et DELETE démontrables avant l’affectation. Une intervention affectée conserve sa trace. Une contrainte unique sur alertId empêche une seconde affectation.

L’intervention est validée localement avant l’appel de synchronisation. Un marqueur persistant permet de reprendre cet appel si le service alertes tombe entre les deux écritures. Le service alertes relit l’intervention enregistrée avant de changer de statut. La résolution reprend le compte rendu de l’intervention clôturée.

Le destinataire est le contact de confiance mémorisé pour cette alerte. La publication est persistante et confirmée par RabbitMQ. Le consommateur mémorise l’identifiant alerte/statut après acceptation SMTP. Une coupure entre l’acceptation SMTP et l’enregistrement local peut provoquer un second envoi. Les essais fournis couvrent l’arrêt et le redémarrage du consommateur.

Le quota porte sur GET /api/shifts/available via la Gateway, quatre requêtes par fenêtre de deux secondes pour cette instance. Le cinquième appel reçoit 429 et Retry-After: 2. Les appels directs des services et les autres routes restent disponibles. Le cache est local au processus alertes, borné à 500 dossiers, datés par observeLe. Les écritures et transitions invalident la clé locale.

[Ouvrir le schéma de ce jalon](diagrammes/architecture.svg). Les rapports de référence figurent dans `../VALIDATION/V6/`.

Le fichier config-repo.bundle archive également l’historique Git du dépôt de configuration. Depuis le jalon, `git bundle list-heads config-repo.bundle` affiche la branche et son commit.
