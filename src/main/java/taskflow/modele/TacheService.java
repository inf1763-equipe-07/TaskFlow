
package taskflow.modele;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Garde la liste des tâches et applique les règles qui les concernent.
 */
public class TacheService {

    private static final Logger logger =
            LoggerFactory.getLogger(TacheService.class);

    private final TacheRepository repository;
    private final List<Tache> taches = new ArrayList<>();

    private int prochainId = 1;

    public TacheService(TacheRepository repository) {
        this.repository = repository;
        logger.info("Service des tâches initialisé.");
    }

    public List<Tache> lister() {
        return List.copyOf(taches);
    }

    public Optional<Tache> trouver(int id) {
        for (Tache tache : taches) {
            if (tache.id() == id) {
                return Optional.of(tache);
            }
        }

        return Optional.empty();
    }

    /**
     * Remplace toutes les tâches et recalcule le prochain identifiant.
     */
    public void remplacer(List<Tache> nouvelles) {
        List<Tache> copie = List.copyOf(nouvelles);

        taches.clear();
        taches.addAll(copie);

        prochainId = taches.stream()
                .mapToInt(Tache::id)
                .max()
                .orElse(0) + 1;

        logger.info(
                "Liste des tâches remplacée : {} tâche(s).",
                taches.size());
    }

    private int prendreProchainId() {
        return prochainId++;
    }

    // --- Domaine Ajout ---

    public void validerTitre(String titre)
            throws SaisieInvalideException {

        if (titre == null || titre.isBlank()) {
            logger.warn("Tentative d'ajout avec un titre vide.");
            throw new SaisieInvalideException(
                    "Le titre est obligatoire.");
        }
    }

    public Priorite interpreterPriorite(String saisie)
            throws SaisieInvalideException {

        if (saisie == null || saisie.isBlank()) {
            return Priorite.NORMALE;
        }

        try {
            return Priorite.depuisLibelle(saisie);
        } catch (SaisieInvalideException e) {
            logger.warn(
                    "Priorité invalide saisie : {}.",
                    saisie);
            throw e;
        }
    }

    public LocalDate interpreterEcheance(String saisie)
            throws SaisieInvalideException {

        if (saisie == null || saisie.isBlank()) {
            return null;
        }

        if (!saisie.matches("\\d{4}-\\d{2}-\\d{2}")) {
            logger.warn(
                    "Format de date invalide : {}.",
                    saisie);

            throw new SaisieInvalideException(
                    "La date doit respecter le format AAAA-MM-JJ.");
        }

        try {
            return LocalDate.parse(saisie);
        } catch (DateTimeParseException e) {
            logger.warn(
                    "Date inexistante saisie : {}.",
                    saisie);

            throw new SaisieInvalideException(
                    "La date indiquée n'existe pas dans le calendrier.");
        }
    }

    public Tache ajouter(String titre)
            throws SaisieInvalideException {
        return ajouter(titre, null, null);
    }

    public Tache ajouter(
            String titre,
            String prioriteSaisie)
            throws SaisieInvalideException {
        return ajouter(titre, prioriteSaisie, null);
    }

    public Tache ajouter(
            String titre,
            String prioriteSaisie,
            LocalDate echeance)
            throws SaisieInvalideException {

        validerTitre(titre);
        Priorite priorite = interpreterPriorite(prioriteSaisie);

        Tache nouvelle = new Tache(
                prendreProchainId(),
                titre,
                priorite,
                echeance,
                Statut.A_FAIRE
        );

        taches.add(nouvelle);

        logger.info(
                "Tâche ajoutée : identifiant {}, priorité {}.",
                nouvelle.id(),
                nouvelle.priorite());

        return nouvelle;
    }

    // --- Domaine Sauvegarde ---

    public void sauvegarder() throws IOException {
        repository.sauvegarder(lister());

        logger.info(
                "Sauvegarde effectuée : {} tâche(s).",
                taches.size());
    }

    // --- Domaine Chargement ---

    public void chargerDepuis(Path sauvegarde)
            throws IOException {

        List<Tache> chargees = repository.charger(sauvegarde);

        remplacer(chargees);

        logger.info(
                "Chargement terminé depuis {} : {} tâche(s).",
                sauvegarde,
                chargees.size());
    }
}
