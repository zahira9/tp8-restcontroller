package ma.uca.mlia.rest;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * TP 8 - Service RESTful expose par @RestController.
 *
 * Points cles du TP :
 *  - @RestController = @Controller + @ResponseBody (le retour est serialise en JSON)
 *  - @RequestMapping fixe le chemin de base /api/etudiants
 *  - les verbes HTTP (@GetMapping, @PostMapping, ...) decrivent l'action
 *  - ResponseEntity permet de maitriser statut + en-tetes
 *  - @PathVariable lit une valeur d'URL, @RequestParam un parametre de requete
 *  - @Valid declenche la validation des contraintes (jakarta.validation)
 */
@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantRepository repository;

    public EtudiantController(EtudiantRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Etudiant> tous() {
        return repository.findAll();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Etudiant parId(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new EtudiantIntrouvable(id));
    }

    // Exemple de @RequestParam : /api/etudiants/recherche?nom=Amina
    @GetMapping("/recherche")
    public List<Etudiant> rechercher(@RequestParam String nom) {
        return repository.findAll().stream()
                .filter(e -> e.nom().toLowerCase().contains(nom.toLowerCase()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<Etudiant> creer(@Valid @RequestBody Etudiant etudiant) {
        Etudiant cree = repository.save(new Etudiant(null, etudiant.nom(), etudiant.email(), etudiant.age()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @PutMapping("/{id}")
    public Etudiant modifier(@PathVariable Long id, @Valid @RequestBody Etudiant etudiant) {
        repository.findById(id).orElseThrow(() -> new EtudiantIntrouvable(id));
        return repository.save(new Etudiant(id, etudiant.nom(), etudiant.email(), etudiant.age()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!repository.delete(id)) {
            throw new EtudiantIntrouvable(id);
        }
        return ResponseEntity.noContent().build();
    }

    // --- gestion des erreurs : reponse JSON coherente ---

    @ExceptionHandler(EtudiantIntrouvable.class)
    public ResponseEntity<Map<String, Object>> introuvable(EtudiantIntrouvable ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("status", 404, "message", ex.getMessage()));
    }

    static class EtudiantIntrouvable extends RuntimeException {
        EtudiantIntrouvable(Long id) {
            super("Etudiant " + id + " introuvable");
        }
    }
}
