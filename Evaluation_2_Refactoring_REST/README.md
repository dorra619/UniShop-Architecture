# Évaluation 2 — Refactoring et API REST UniShop

## Objectif
Refactoriser le code initial d’UniShop (Servlets/JSP/JDBC) selon les principes de qualité
logicielle, puis exposer ses fonctionnalités métier sous forme d’une API REST documentée et
testée. **Les règles métier ne sont pas modifiées** : catalogue, recherche, commande,
validation e-mail, calcul du total, décrémentation atomique du stock.

## Provenance du code
Le dossier `Archi/UniShop_Servlets_JSP` ne contenait pas de `src/`. Les sources ont été
retrouvées dans `C:\Users\user\Downloads\UniShop_Servlets_JSP_MySQL.zip` (ZIP fourni), copiées
intactement dans `Evaluation_1_Deployment/source_from_zip/`. Le projet ci-dessous est une
**réécriture structurée** de ces sources : aucun fichier original n’a été modifié.

## Structure du projet `unishop-rest/`

```
src/main/java/tn/unishop/rest/
├── UniShopRestApplication.java      Point d'entrée Spring Boot
├── config/OpenApiConfig.java        Métadonnées OpenAPI
├── domain/                          Produit, Client, Commande, LigneCommande (records)
├── dto/                             ProduitDTO, CommandeRequestDTO, CommandeResponseDTO,
│                                    LigneCommandeDTO, ErreurDTO  (entités jamais exposées)
├── mapper/ProduitMapper.java        Conversion domaine → DTO
├── repository/                      ProduitRepository, CommandeRepository (JdbcTemplate, SQL centralisé)
├── service/                         CatalogueService, CommandeService (@Transactional, règles métier)
├── web/                             ProduitController, CommandeController (@Valid, codes HTTP)
└── exception/                       RessourceIntrouvableException, RegleMetierException,
                                     GestionnaireErreurs (@RestControllerAdvice)
src/main/resources/application.properties   Port 8086, MySQL unishop_db, Swagger
src/test/java/...                    11 tests JUnit (MockMvc + Mockito)
Tests/tests/*.json                   Corps de requêtes pour les tests HTTP reproductibles
```

## Endpoints

| Méthode | URL | Résultat |
|---|---|---|
| GET | `/api/produits` | Catalogue (200) |
| GET | `/api/produits/{id}` | Détail (200) ou 404 |
| GET | `/api/produits/recherche?q=...` | Recherche (200) |
| POST | `/api/commandes` | Création (201), validation (400), stock (409) |
| GET | `/api/commandes/{id}` | Consultation (200) ou 404 |
| GET | `/v3/api-docs` | Spécification OpenAPI |
| GET | `/swagger-ui/index.html` | Documentation interactive |

## Lancement

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
mvn -B package          # ou le chemin vers votre installation Maven portable
& 'C:\Program Files\Java\jdk-17\bin\java.exe' -jar target\unishop-rest-2.0.0.jar
```

Base : `unishop_db` sur `localhost:3306`, utilisateur `root`, mot de passe vide (déjà importée
en évaluation 1).

## Tests

- `mvn -B package` : **11 tests réussis** ; rapports conservés dans `Tests/surefire/`.
- `scripts\test_api.ps1` : tests HTTP reproductibles (curl) avec corps JSON dans `Tests/tests/`.
- `scripts\verify_api.ps1` : re-vérification HTTP réelle (sorties dans `Tests/recheck/`).
- Résultats détaillés : `Tests/eval2_*.json`, `Tests/http_summary.json` (premier run, corps manquants sur les POST), `Tests/recheck/http_summary_recheck.json` (run vérifié : 200/200/200/404/201/400/409/200).
- Captures : `Captures/01_swagger_ui.png` à `Captures/04_openapi_docs.png`.
- Rapport : `Rapport/Rapport_Evaluation_2.pdf`.

## Qualité appliquée (cours Qualité logicielle)
- **Séparation des préoccupations** : HTTP / règles métier / persistance / documentation.
- **Faible couplage** : dépendances par constructeur, DTO aux frontières, mapper explicite.
- **Forte cohésion** : une classe = une responsabilité ; une règle métier = une méthode du service.
- **Testabilité** : MockMvc sans contexte Spring complet et Mockito sur le service.
- **Gestion d’erreurs uniforme** : un seul `@RestControllerAdvice`, codes HTTP explicites.
