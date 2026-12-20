# Évaluation 3 — Architecture SOA et orchestration BPMN

## Objectif
Exploiter l’API REST de l’évaluation 2 comme ensemble de services web, concevoir un processus
métier BPMN 2.0 et démontrer le rôle de l’orchestrateur dans la coordination des services.

## Ce qui est livré
- `unishop-orchestrateur/` : application Spring Boot 3.5.6 intégrant le moteur **Camunda 7.24.0**.
- `unishop-orchestrateur/src/main/resources/processes/unishop-commande.bpmn` : processus
  BPMN 2.0 exécutable (`isExecutable="true"`), avec formulaire de démarrage, service tasks,
  passerelle exclusive et historique activé.
- `delegate/` : quatre `JavaDelegate` Spring qui consomment les endpoints REST de l’Éval 2 :
  vérification produit, création de commande, refus métier, notification.
- `web/OrchestrationController.java` : façade `POST /process/commandes` et endpoints de
  traçabilité (`/process/definition`, `/process/instances`).
- Tests JUnit + test d’exécution BPMN, script HTTP reproductible, captures et rapport.

## Processus BPMN
```
Début → Vérifier le produit (GET /api/produits/{id})
      → Passerelle « Stock suffisant ? »
          oui → Passer commande (POST /api/commandes)
          non → Refuser (règle métier)
      → Notifier le résultat → Fin
```

Variables d’entrée : `produitId`, `nom`, `email`, `quantite`.
Variables de sortie : `statut`, `commandeId`, `montantTotal`, `motif`, `notificationFinale`.
L’historique Camunda conserve la liste ordonnée des activités exécutées, renvoyée dans le champ
`activites` de la réponse : c’est la preuve directe de l’orchestration.

## Lancement

```powershell
# 1. API REST Éval 2 (fournisseur de services) sur le port 8086
& 'C:\Program Files\Java\jdk-17\bin\java.exe' -jar `
  '..\Evaluation_2_Refactoring_REST\unishop-rest\target\unishop-rest-2.0.0.jar'

# 2. Orchestrateur BPMN sur le port 8087
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
mvn -B package          # ou le chemin vers votre installation Maven portable
& 'C:\Program Files\Java\jdk-17\bin\java.exe' -jar target\unishop-orchestrateur-3.0.0.jar

# 3. Tests HTTP
powershell -File .\scripts\test_orchestration.ps1
```

Base interne du moteur : H2 en mémoire `camunda_unishop` (historique des instances).
Base métier : MySQL `unishop_db` sur `localhost:3306`, inchangée.

## Résultats
- `mvn -B package` : **6 tests réussis**, dont 3 exécutent le BPMN dans Camunda ; rapports dans `Tests/surefire/`.
- Tests HTTP : 201 (acceptée), 201 (refusée), 400 (validation), 200 (définition/instances/engine-rest).
- Preuves : `Tests/eval3_*.json`, `Tests/http_summary.json`, `Tests/orch.out.log`.
- Diagrammes et captures : `Captures/01_definition_processus.png` à `Captures/06_sequence_orchestration.png`.
- Rapport : `Rapport/Rapport_Evaluation_3.pdf`.

## Principes SOA mis en œuvre
- **Services réutilisables** : les endpoints REST de l’Éval 2 sont consommés tels quels.
- **Contrat explicite** : JSON + OpenAPI côté fournisseur, DTO côté orchestrateur.
- **Faible couplage** : le client ne connaît que l’orchestrateur ; les delegates portent les appels.
- **Orchestration centralisée** : la passerelle BPMN décide du chemin selon le stock.
- **Observabilité** : historique Camunda des activités et des variables, visible via
  `/process/instances` et `/engine-rest`.
