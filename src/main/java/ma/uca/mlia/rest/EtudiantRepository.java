package ma.uca.mlia.rest;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

// Stockage en memoire : suffisant pour illustrer un service REST.
@Repository
public class EtudiantRepository {

    private final ConcurrentHashMap<Long, Etudiant> etudiants = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Etudiant> findAll() {
        return etudiants.values().stream().sorted((a, b) -> Long.compare(a.id(), b.id())).toList();
    }

    public Optional<Etudiant> findById(Long id) {
        return Optional.ofNullable(etudiants.get(id));
    }

    public Etudiant save(Etudiant e) {
        long id = e.id() != null ? e.id() : sequence.incrementAndGet();
        Etudiant saved = new Etudiant(id, e.nom(), e.email(), e.age());
        etudiants.put(id, saved);
        return saved;
    }

    public boolean delete(Long id) {
        return etudiants.remove(id) != null;
    }
}
