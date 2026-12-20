# UniShop â€” Ã‰valuation 4 : Architecture Microservices

**RÃ©alisÃ© par : Dorra Farhat**  
**Date : 18/12/2026**

Cette version est sÃ©parÃ©e des Ã‰valuations 1, 2 et 3. Elle rÃ©utilise les contrats JSON et les rÃ¨gles mÃ©tier dÃ©jÃ  dÃ©veloppÃ©es, sans modifier les versions prÃ©cÃ©dentes.

## Architecture dÃ©ployÃ©e

| Composant | Port | ResponsabilitÃ© | Base de donnÃ©es |
|---|---:|---|---|
| `Gateway` | 8090 | Point d'entrÃ©e unique, routage HTTP rÃ©el, `/api/sante` | aucune |
| `catalog-service` | 8091 | Catalogue, recherche, rÃ©servation atomique et idempotente du stock | H2 `catalogdb` |
| `order-service` | 8092 | Commandes, dÃ©cision stock, saga, clients HTTP | H2 `orderdb` |
| `notification-service` | 8093 | RÃ©ception et persistance des Ã©vÃ©nements | H2 `notificationdb` |

Les communications `gateway -> services` et `order-service -> catalog/notification` sont de vrais appels `RestTemplate` sur HTTP/JSON. Aucune communication n'est simulÃ©e dans les tests de bout en bout.

## Ports publics via la passerelle

- `GET  http://localhost:8090/health`
- `GET  http://localhost:8090/api/sante`
- `GET  http://localhost:8090/api/produits`
- `GET  http://localhost:8090/api/produits/{id}`
- `GET  http://localhost:8090/api/produits/recherche?q=souris`
- `POST http://localhost:8090/api/commandes`
- `GET  http://localhost:8090/api/commandes/{id}`
- `GET  http://localhost:8090/api/notifications`

## Construire et tester

PrÃ©requis : JDK 17, Maven 3.9.9 (ou Maven prÃ©sent dans le PATH).

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -B test
mvn -B -DskipTests clean package
.\scripts\start_all.ps1
Start-Sleep -Seconds 20
.\scripts\test_e2e.ps1
.\scripts\stop_all.ps1
```

Si Maven n'est pas dans le PATH :

```powershell
mvn -B test          # ou le chemin vers votre installation Maven portable
```

## RÃ©sultats rÃ©els obtenus

- `mvn -B test` : **BUILD SUCCESS â€” 8 tests, 0 Ã©chec, 0 erreur**.
- **14 appels HTTP de bout en bout**, tous avec le code attendu :
  - `/api/sante` : 200, trois services `UP` et rÃ©ellement contactÃ©s ;
  - commande valide : **201**, `CONFIRMEE`, rÃ©fÃ©rence `ORD-9E11CFC9`, montant `99.8`, notification envoyÃ©e ;
  - stock insuffisant : **409**, `REFUSEE`, aucun POST de rÃ©servation ;
  - donnÃ©es invalides : **400** avec dÃ©tails de validation ;
  - stock du produit 2 aprÃ¨s rÃ©servation : **38** (initial 40) ;
  - notifications persistÃ©es : **2** (`CONFIRMEE` et `REFUSEE`).
- Traces interservices authentiques : `Tests/echange_traces.txt`.
- RÃ©ponses HTTP complÃ¨tes : `Tests/e4_*.json` et `Tests/http_summary.json`.
- Logs de build : `Tests/maven_test.log`, `Tests/maven_package.log`.
- Logs applicatifs : `Tests/<service>.out.log` et `Tests/<service>.err.log`.

## Livrables

- Source : les quatre modules Maven `catalog-service`, `order-service`, `notification-service`, `Gateway`.
- Rapport PDF : `Rapport/Rapport_Evaluation_4.pdf`.
- SchÃ©mas et captures : `Captures/01_...png` Ã  `Captures/08_...png`.
- Scripts reproductibles : `scripts/`.
- Corps de requÃªtes de test : `Tests/` (le script `test_e2e.ps1` utilise ce dossier).
- Rapports de tests JUnit archivÃ©s : `Tests/surefire/`.
- PrÃ©paration GitHub : `GITHUB_PREP.md`, `.gitignore`.

## GitHub

Le dÃ©pÃ´t local est prÃªt (commits locaux), mais aucun dÃ©pÃ´t GitHub n'a encore Ã©tÃ© crÃ©Ã© ni poussÃ© tant que l'URL du dÃ©pÃ´t cible n'est pas fournie. Voir `GITHUB_PREP.md` pour la procÃ©dure. Les liens du `README.md` racine et de `Rapport_Complet.md` utilisent le placeholder `<REPO_URL>` et doivent Ãªtre remplacÃ©s aprÃ¨s publication.

