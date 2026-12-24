# TP 8 — Services RESTful avec Spring `@RestController`

API REST de gestion d'étudiants illustrant `@RestController`, les verbes HTTP,
`ResponseEntity`, la validation et la gestion d'erreurs.

📄 **Rapport : [docs/RAPPORT-TP08.md](docs/RAPPORT-TP08.md)**

## Aperçu

![Appels a l API REST](docs/screenshots/tp8-api.png)

## Lancer

```powershell
mvn clean verify          # compile + 6 tests
java -jar target/tp8-restcontroller.jar
```

Service disponible sur <http://localhost:8095/api/etudiants>.

## API

| Méthode | Chemin | Réponse |
|---|---|---|
| GET | `/api/etudiants` | liste (200) |
| GET | `/api/etudiants/{id}` | 200 ou 404 JSON |
| GET | `/api/etudiants/recherche?nom=…` | filtrée (200) |
| POST | `/api/etudiants` | 201 + `Location` |
| PUT | `/api/etudiants/{id}` | 200 |
| DELETE | `/api/etudiants/{id}` | 204 |

Exemple :

```bash
curl -X POST http://localhost:8095/api/etudiants \
  -H "Content-Type: application/json" \
  --data-binary @etudiant.json     # {"nom":"Amina","email":"amina@uca.ac.ma","age":21}
```

## Points clés

| Notion | Illustration |
|---|---|
| `@RestController` | retour sérialisé en JSON (équivalent `@Controller` + `@ResponseBody`) |
| `@RequestMapping` / `@GetMapping`… | chemin de base + verbes HTTP |
| `@PathVariable` / `@RequestParam` | `/etudiants/1` et `?nom=` |
| `ResponseEntity` | statut 201/204 + en-tête `Location` |
| `@Valid` | `@NotBlank`, `@Email`, `@Min(17)` → 400 |
| `@ExceptionHandler` | erreur JSON homogène |

## Validation

```
Tests run: 6, Failures: 0, Errors: 0  →  BUILD SUCCESS
```
