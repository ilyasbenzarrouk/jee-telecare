# Init · Concevoir Tele-Care

Ouvrir **diagrammes/classes.svg** puis **diagrammes/architecture.svg** dans Edge ou Firefox. Les sources Graphviz DOT sont fournies. Ce jalon se présente hors ligne. Le premier exécutable apparaît dans jalon_1.

Le dossier bénéficiaire et ses contacts appartiennent à un service. Les protocoles et l’alerte appartiennent au service principal. Une alerte concerne un bénéficiaire et utilise un protocole. Une intervention au plus peut réserver cette alerte. Le service interventions sélectionne l’assistant et vérifie sa disponibilité dans le planning à l’instant de l’alerte. Les relations locales portent leurs multiplicités. Les flèches pointillées franchissent une frontière de service par identifiant ou par consultation.

Cycle de l’alerte : DECLENCHEE → PRISE_EN_CHARGE → RESOLUE. L’intervention peut commencer en BROUILLON. Une fois AFFECTEE, elle passe SUR_PLACE à l’arrivée et CLOTUREE avec un compte rendu. Deux transitions d’alerte donnent lieu à un avis au contact de confiance.

| Association | Multiplicités |
|---|---|
| Beneficiary — Contact | Un contact appartient à 1 bénéficiaire. Un bénéficiaire possède 0 à plusieurs contacts. |
| Protocol — Alert | Une alerte utilise 1 protocole. Un protocole encadre 0 à plusieurs alertes. |
| Alert → Beneficiary | Une alerte référence 1 bénéficiaire. Un bénéficiaire peut déclencher plusieurs alertes. |
| Intervention → Alert | Chaque intervention concerne 1 alerte. Une alerte peut avoir 0 ou 1 intervention. |
| Intervention → User | Une intervention désigne 1 assistant. Un assistant peut réaliser plusieurs interventions. |
| Shift → User | Un créneau désigne 1 assistant. Un assistant peut assurer plusieurs permanences. |

Contrôle de conception : compter les cinq services métier sur le SVG, repérer les deux bases portant les agrégats à plusieurs entités, puis suivre la dépendance Intervention → Shift. Dans le dossier parent, exécuter `git show v0.0:jalon_init/README.md`.
