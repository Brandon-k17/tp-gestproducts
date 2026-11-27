# API REST de gestion de produits

Projet EC1 – EADL 4. API REST qui gère le catalogue de produits d'une boutique :
création, consultation, modification, suppression, ajustement du stock et catégories.

## Technologies

| Élément | Version |
|---|---|
| Java | 17 |
| Spring Boot | 4.0.10 (Web MVC, Data JPA, Validation) |
| Base de données | MySQL 8+ (H2 en mémoire pour les tests) |
| Documentation | springdoc-openapi 3.0.3 (Swagger UI) |
| Mapping entité ↔ DTO | MapStruct 1.6.3 |
| Tests | JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo 0.8.14 |
| Qualité | SonarQube Community Build (Docker) |

> Le sujet propose Java 21 ; le projet est compilé en Java 17, qui est la version minimale supportée par Spring Boot 4.

## Architecture

```
com.example.gestproducts
├── GestproductsApplication.java
├── config/          OpenApiConfig
├── controllers/     ProductController, CategoryController, GlobalExceptionHandler
├── dto/             ProductRequest, ProductResponse, ProductFilter, StockAdjustmentRequest,
│                    CategoryRequest, CategoryResponse, ApiError, FieldViolation
├── entities/        Product, Category
├── mappers/         ProductMapper, CategoryMapper (MapStruct)
├── repositories/    ProductRepository, CategoryRepository
├── services/
│   ├── interfaces/       ProductServiceInt, CategoryServiceInt
│   ├── implementations/  ProductService, CategoryService
│   └── exceptions/       BusinessException et ses sous-classes
└── utils/           ProductConstraints, SortParser
```

Une requête traverse : Controller → Service → Repository → MySQL. Les exceptions métier levées par le
service sont transformées en JSON `ApiError` par `GlobalExceptionHandler`.

## Prérequis

- JDK 17
- MySQL démarré sur `localhost:3306` (WAMP, XAMPP ou Docker). La base `gestproducts` est créée automatiquement.
- Maven n'est pas nécessaire : le wrapper `mvnw` est fourni.

Par défaut, l'application se connecte à MySQL avec l'utilisateur `root` sans mot de passe et écoute sur le
port `8081` (voir `src/main/resources/application.properties`). Spring Boot permet de changer ces valeurs
avec des variables d'environnement, par exemple `SPRING_DATASOURCE_PASSWORD` ou `SERVER_PORT`.

## Lancer l'application

```powershell
.\mvnw.cmd spring-boot:run
```

Si le port 8081 est déjà pris :

```powershell
$env:SERVER_PORT=8082; .\mvnw.cmd spring-boot:run
```

- Swagger UI : http://localhost:8081/swagger-ui/index.html
- Description OpenAPI : http://localhost:8081/v3/api-docs (copie exportée dans `docs/openapi.json`)

## Lancer les tests et la couverture

```powershell
.\mvnw.cmd clean verify
```

Le rapport JaCoCo est généré dans `target/site/jacoco/index.html`.

## Analyse SonarQube

```powershell
docker run -d --name sonarqube -p 9000:9000 -e SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true sonarqube:community
.\mvnw.cmd clean verify sonar:sonar "-Dsonar.token=<JETON>"
```

Le jeton se génère dans SonarQube : Mon compte → Sécurité.

## Endpoints

| Verbe | URI | Action | Statuts |
|---|---|---|---|
| POST | /api/v1/products | Créer un produit | 201, 400, 404, 409 |
| GET | /api/v1/products | Lister (page, size, sort, name, categoryId, minPrice, maxPrice) | 200, 400 |
| GET | /api/v1/products/{id} | Consulter un produit | 200, 400, 404 |
| PUT | /api/v1/products/{id} | Modifier un produit | 200, 400, 404, 409 |
| PATCH | /api/v1/products/{id}/stock | Ajuster le stock | 200, 400, 404, 409 |
| DELETE | /api/v1/products/{id} | Supprimer un produit | 204, 400, 404 |
| POST | /api/v1/categories | Créer une catégorie | 201, 400, 409 |
| GET | /api/v1/categories | Lister les catégories | 200 |

Exemple : `GET /api/v1/products?page=0&size=10&sort=price,desc&name=portable&minPrice=1000`

Une collection Postman est fournie dans `docs/gestproducts.postman_collection.json`.
