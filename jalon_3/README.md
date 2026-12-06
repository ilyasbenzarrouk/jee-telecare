# V3 · Configuration Git centralisée

Config Server sert config-repo/application.properties et les fichiers nommés comme les applications. Chaque client importe le serveur au démarrage. GET /preuve/config montre les deux valeurs injectées.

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

## Vérification

Ouvrir http://localhost:8090/api/beneficiaries. Le statut 200 et un tableau JSON confirment que la route métier répond. Un tableau vide est normal avant la première création. Avec Newman, suivre les dossiers suivants dans l’ordre. Les tests créent leurs données et conservent les identifiants retournés.

- `postman/01-crud.json`
- `postman/02-routes.json`
- `postman/03-config.json`

Le dossier config-repo est suivi par Git. Au démarrage, Config Server initialise ou met à jour son dépôt Git local. Pour lancer depuis un répertoire de travail personnalisé dans IntelliJ, définir TELE_CONFIG_DIR sur le chemin absolu de ce dossier. Ouvrir http://localhost:8888/service-alertes/default puis http://localhost:8083/preuve/config.

[Ouvrir le schéma de ce jalon](diagrammes/architecture.svg). Les rapports de référence figurent dans `../VALIDATION/V3/`.

Le fichier config-repo.bundle archive également l’historique Git du dépôt de configuration. Depuis le jalon, `git bundle list-heads config-repo.bundle` affiche la branche et son commit.
