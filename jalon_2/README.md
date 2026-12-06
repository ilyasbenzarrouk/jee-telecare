# V2 · Découverte et routage

Chaque client s’enregistre dans Eureka. La Gateway déclare cinq routes lb://. La collection 02 crée des exemples, puis compare les réponses directes et routées au même identifiant.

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
| 1 | eureka-server | 8761 |
| 2 | service-beneficiaires | 8082 |
| 3 | service-utilisateurs | 8081 |
| 4 | service-astreintes | 8086 |
| 5 | service-alertes | 8083 |
| 6 | service-interventions | 8084 |
| 7 | api-gateway | 8090 |

## Vérification

Ouvrir http://localhost:8090/api/beneficiaries. Le statut 200 et un tableau JSON confirment que la route métier répond. Un tableau vide est normal avant la première création. Avec Newman, suivre les dossiers suivants dans l’ordre. Les tests créent leurs données et conservent les identifiants retournés.

- `postman/01-crud.json`
- `postman/02-routes.json`

[Ouvrir le schéma de ce jalon](diagrammes/architecture.svg). Les rapports de référence figurent dans `../VALIDATION/V2/`.
