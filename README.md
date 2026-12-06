# Tele-Care · Maison Safran

Une bénéficiaire signale une chute. La permanence retrouve son dossier et son contact de confiance, vérifie le protocole, puis affecte un assistant disponible. Son arrivée et son compte rendu mettent fin à l’intervention. Le contact reçoit un avis à la prise en charge et un autre à la résolution. Tous les exemples sont fictifs.

**Version disponible dans cet instantané Git : Résilience et limitation de débit (v6.0).** Chaque répertoire contient son propre projet. Pour la soutenance finale, ouvrir `jalon_6/pom.xml` dans IntelliJ. Pour la conception, ouvrir [le modèle métier](jalon_init/diagrammes/classes.svg) et [l’architecture cible](jalon_init/diagrammes/architecture.svg) dans un navigateur.

| Jalon | Contenu | Dossier |
|---|---|---|
| Init | Conception | [jalon_init](jalon_init/README.md) |
| V1 | Services métier et bases isolées | [jalon_1](jalon_1/README.md) |
| V2 | Découverte et routage | [jalon_2](jalon_2/README.md) |
| V3 | Configuration Git centralisée | [jalon_3](jalon_3/README.md) |
| V4 | Alerte et intervention par OpenFeign | [jalon_4](jalon_4/README.md) |
| V5 | RabbitMQ et messagerie SMTP | [jalon_5](jalon_5/README.md) |
| V6 | Résilience et limitation de débit | [jalon_6](jalon_6/README.md) |

## Repères métier

| Application | Port | Données ou responsabilité |
|---|---:|---|
| service-beneficiaires | 8082 | Profil, contacts, email et désignation du contact de confiance |
| service-alertes | 8083 | Protocoles, alertes et transitions DECLENCHEE → PRISE_EN_CHARGE → RESOLUE |
| service-interventions | 8084 | Décision d’affectation, arrivée, clôture et compte rendu |
| service-utilisateurs | 8081 | Identité, rôle et statut actif de l’assistant |
| service-astreintes | 8086 | Créneaux dans l’intervalle [début, fin[ et recherche à l’heure du déclenchement |
| config-server | 8888 | Spring Cloud Config, dépôt Git local |
| eureka-server | 8761 | Registre des instances |
| api-gateway | 8090 | Spring Cloud Gateway et routes par nom |
| service-notification | 8085 | Consommateur AMQP et expéditeur SMTP |
| RabbitMQ | 5672 / 15672 | AMQP / interface de gestion |
| Mailpit | 1025 / 8025 | SMTP / boîte de réception de démonstration |

Le modèle conserve les attributs de la fiche 9. `Contact.email`, `Contact.confiance`, `Alert.protocolId` et `Shift` complètent le sujet. Chaque application métier utilise un fichier H2 distinct. Les références distantes sont numériques. Les deux associations locales bénéficiaire–contact et protocole–alerte sont protégées par des clés étrangères.

## Sources pédagogiques

[Fiche officielle, ouvrir « Fiche 9 — Tele-Care »](https://sites.google.com/view/khalil-salim/projets-en-microservice) · [Exemple technique tp-ms-ecom](https://github.com/salimk/tp-ms-ecom).

## Commencer sur Windows 10

Depuis le dossier contenant ce README, ouvrir PowerShell et saisir `.\telecare.cmd diagnostic 6`. Suivre ensuite [le tutoriel Windows](TUTORIEL-A-Z-WINDOWS10.txt). La [fiche Postman Guest](POSTMAN-GUEST.txt) contient les URL et JSON à saisir. Le [scénario de dix minutes](DEMO-SOUTENANCE.txt) et la [fiche des 20 critères](FICHE-PROF-20-CRITERES.txt) accompagnent la présentation.

[Résultats réels, méthode et limites](VALIDATION/BILAN.md). Les rapports JSON Newman contiennent les corps de réponse. Les fichiers PREUVES-HTTP.txt les décodent pour une lecture directe.

## Historique

`git tag --list` montre v0.0 à v6.0. Pour explorer une étape sans modifier ce dossier, utiliser par exemple `git worktree add --detach ..\Tele-Care-V4 v4.0`, puis ouvrir `..\Tele-Care-V4\jalon_4\pom.xml`. Chaque commit ajoute le jalon correspondant et conserve ses archives précédentes.
