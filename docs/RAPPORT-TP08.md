# TP 8 — Services RESTful avec Spring `@RestController`

**Cours :** Architecture Microservices (chapitre 8 — Services Web RESTful avec Spring MVC)
**Objectif :** exposer une ressource métier en **REST/JSON** avec Spring Boot, en appliquant
les bonnes pratiques HTTP : verbes, codes de statut, en-tête `Location`, validation,
gestion d'erreurs.

---

## 1. Ce que fait `@RestController`

```java
@RestController                 // = @Controller + @ResponseBody
@RequestMapping("/api/etudiants")
public class EtudiantController { ... }
```

* **`@RestController`** : les valeurs de retour sont écrites **directement dans le corps**
  de la réponse (sérialisées en JSON par Jackson), sans passer par une vue.
* **`@RequestMapping`** : préfixe commun à toutes les routes du contrôleur.
* Les annotations de **verbe** indiquent l'action HTTP (et non le chemin) :

| Annotation | Verbe | Usage |
|---|---|---|
| `@GetMapping` | GET | lecture (sans effet de bord) |
| `@PostMapping` | POST | création |
| `@PutMapping` | PUT | remplacement/mise à jour |
| `@DeleteMapping` | DELETE | suppression |

---

## 2. API réalisée

Ressource : **étudiant** (`id`, `nom`, `email`, `age`).

| Méthode | Chemin | Réponse | Statut |
|---|---|---|---|
| GET | `/api/etudiants` | liste complète | 200 |
| GET | `/api/etudiants/{id}` | un étudiant | 200 / **404** |
| GET | `/api/etudiants/recherche?nom=…` | filtrée | 200 |
| POST | `/api/etudiants` | étudiant créé | **201** + `Location` |
| PUT | `/api/etudiants/{id}` | étudiant modifié | 200 / 404 |
| DELETE | `/api/etudiants/{id}` | — | **204** / 404 |

### Points d'implémentation

| Notion | Où | Pourquoi |
|---|---|---|
| `@RequestBody` | `creer`, `modifier` | désérialise le JSON en objet |
| `@PathVariable` | `/ {id}` | extrait une valeur du chemin |
| `@RequestParam` | `?nom=` | extrait un paramètre de requête |
| `ResponseEntity` | `creer`, `supprimer` | contrôle fin du statut **et** des en-têtes |
| `ServletUriComponentsBuilder` | `creer` | construit l'URL de la ressource créée (`Location`) |
| `@Valid` + contraintes | `Etudiant` | `@NotBlank`, `@Email`, `@Min(17)` → **400** automatique |
| `@ExceptionHandler` | `introuvable` | erreur homogène en JSON : `{"status":404,"message":"…"}` |
| `produces` | `parId` | force la négociation de contenu JSON |
| `record` | `Etudiant` | objet immuable, mapping naturel avec Jackson |

---

## 3. Vérifications

### Tests automatisés (`mvn clean verify`)

```
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Cas couverts : création 201 + en-tête `Location`, lecture par id, 404 JSON,
validation 400 (nom vide, email invalide, âge < 17), recherche par `@RequestParam`,
modification puis suppression (204).

### Appels réels (application démarrée sur le port 8095)

![Appels a l API REST](screenshots/tp8-api.png)

```
POST /api/etudiants
HTTP/1.1 201
Location: http://localhost:8095/api/etudiants/1
{"id":1,"nom":"Amina","email":"amina@uca.ac.ma","age":21}

GET /api/etudiants/999          → 404  {"message":"Etudiant 999 introuvable","status":404}
POST (nom vide, age=10)         → 400
GET /api/etudiants/recherche?nom=a  → [{"id":1,"nom":"Amina",...}]
```

---

## 4. Réflexion : `@RestController` vs `@Controller`

* **`@Controller`** renvoie le **nom d'une vue** (JSP, Thymeleaf) que Spring résout via
  le `ViewResolver` : adapté aux pages HTML.
* **`@RestController`** écrit la valeur de retour dans le corps : adapté aux **API**.
  Pour une méthode isolée d'un `@Controller`, l'équivalent est d'ajouter `@ResponseBody`.
* Une API REST ne transporte **pas** d'état de session : chaque appel porte tout le
  contexte nécessaire (ici l'`id`), ce qui rend le service horizontalement scalable —
  propriété reprise plus loin dans le cours pour les microservices.

## 5. Limites (et prolongements)

* Stockage **en mémoire** (`ConcurrentHashMap`) : les données sont perdues au redémarrage.
  Le prolongement naturel est Spring Data JPA/Hibernate, ou un appel REST vers un autre
  microservice (voir TP 20/21).
* Pas de pagination ni de tri : ajouter `Pageable` pour de gros volumes.
* Pas de documentation : ajouter **Swagger/OpenAPI** (TP 6) pour exposer le contrat.
* Pas de sécurité : Spring Security (TP 14).
