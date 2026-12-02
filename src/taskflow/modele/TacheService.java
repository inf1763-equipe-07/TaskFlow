
package taskflow.modele;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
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

    // L'identifiant que recevra la prochaine tâche créée.
    // Le domaine Ajout s'en sert ; remplacer() le recalcule.
    private int prochainId = 1;

    public TacheService(TacheRepository repository) {
        this.repository = repository;
    }

    /** Toutes les tâches, dans l'ordre où elles ont été créées. */
    public List<Tache> lister() {
        return List.copyOf(taches);
    }

    /** La tâche portant cet identifiant, ou rien si elle n'existe pas. */
    public Optional<Tache> trouver(int id) {
        for (Tache tache : taches) {
            if (tache.id() == id) {
                return Optional.of(tache);
            }
        }
        return Optional.empty();
    }

    /**
     * Remplace toutes les tâches par la liste fournie, puis recalcule
     * l'identifiant de la prochaine tâche (le plus grand identifiant + 1).
     *
     * @param nouvelles liste des tâches qui remplacera la liste actuelle
     * @throws NullPointerException si la liste ou l'une de ses tâches est null
     */
    public void remplacer(List<Tache> nouvelles) {
        List<Tache> copie = List.copyOf(nouvelles);

        taches.clear();
        taches.addAll(copie);

        prochainId = taches.stream()
                .mapToInt(Tache::id)
                .max()
                .orElse(0) + 1;
    }

    /** Donne l'identifiant à utiliser pour une nouvelle tâche. */
    private int prendreProchainId() {
        return prochainId++;
    }

    // --- Début domaine Ajout ---

    public void validerTitre(String titre)
            throws SaisieInvalideException {
        if (titre == null || titre.isBlank()) {
            throw new SaisieInvalideException(
                    "Le titre est obligatoire.");
        }
    }

    public Priorite interpreterPriorite(String saisie)
            throws SaisieInvalideException {
        if (saisie == null || saisie.isBlank()) {
            return Priorite.NORMALE;
        }

        return Priorite.depuisLibelle(saisie);
    }

    public LocalDate interpreterEcheance(String saisie)
            throws SaisieInvalideException {
        if (saisie == null || saisie.isBlank()) {
            return null;
        }

        if (!saisie.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new SaisieInvalideException(
                    "La date doit respecter le format AAAA-MM-JJ.");
        }

        try {
            return LocalDate.parse(saisie);
        } catch (DateTimeParseException e) {
            throw new SaisieInvalideException(
                    "La date indiquée n'existe pas dans le calendrier.");
        }
    }

    public Tache ajouter(String titre)
            throws SaisieInvalideException {
        return ajouter(titre, null, null);
    }

    public Tache ajouter(String titre, String prioriteSaisie)
            throws SaisieInvalideException {
        return ajouter(titre, prioriteSaisie, null);
    }

    public Tache ajouter(String titre, String prioriteSaisie,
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
        return nouvelle;
    }

    // --- Fin domaine Ajout ---


    // --- Début domaine Sauvegarde ---

    /** Confie toutes les tâches au repository, qui les écrit. */
    public void sauvegarder() throws IOException {
        repository.sauvegarder(lister());
        logger.info("Sauvegarde effectuée : {} tâche(s)", taches.size());
    }

    // --- Fin domaine Sauvegarde ---


    // --- Début domaine Chargement ---

    public static List<Tache> charger(Path sauvegarde)
            throws IOException {
        List<String> lignes = Files.readAllLines(
                sauvegarde, StandardCharsets.UTF_8);

        List<Tache> resultat = new ArrayList<>();

        for (int i = 0; i < lignes.size(); i++) {
            String ligne = lignes.get(i).trim();

            if (ligne.isEmpty()) {
                continue;
            }

            String[] champs = ligne.split(";", 5);

            if (champs.length < 5) {
                logger.warn(
                        "Ligne {} ignorée : nombre de champs insuffisant",
                        i + 1);
                continue;
            }

            try {
                resultat.add(parserLigne(champs));
            } catch (Exception e) {
                logger.warn(
                        "Ligne {} ignorée : {}",
                        i + 1,
                        e.getMessage());
            }
        }

        logger.info("{} tâche(s) chargée(s) depuis {}", resultat.size(), sauvegarde);
        return resultat;
    }

    /**
     * Convertit les champs d'une ligne du fichier en objet Tache.
     */
    private static Tache parserLigne(String[] champs)
            throws SaisieInvalideException {

        int id = Integer.parseInt(champs[0].trim());

        Priorite priorite = Priorite.valueOf(
                champs[1].trim().toUpperCase());

        LocalDate echeance = champs[2].trim().isEmpty()
                ? null
                : LocalDate.parse(champs[2].trim());

        Statut statut = Statut.valueOf(
                champs[3].trim().toUpperCase());

        String titre = champs[4].trim();

        return new Tache(id, titre, priorite, echeance, statut);
    }

    public void chargement(Path sauvegarde) {
        try {
            remplacer(charger(sauvegarde));

        } catch (NoSuchFileException e) {
            logger.warn(
                    "Le fichier de sauvegarde n'existe pas : {}",
                    sauvegarde);

        } catch (IOException e) {
            logger.error(
                    "Erreur lors de la lecture du fichier : {}",
                    sauvegarde,
                    e);
        }
    }

    public static Path newDir(Path dossier) throws IOException {
        return Files.createDirectories(dossier);
    }

    public void newFichier(File sauvegarde) {
        try {
            boolean cree = sauvegarde.createNewFile();

            if (cree) {
                logger.info("Nouveau fichier de sauvegarde créé : {}", sauvegarde);
            } else {
                logger.info("Le fichier de sauvegarde existe déjà : {}", sauvegarde);
            }

        } catch (IOException e) {
            logger.error(
                    "Impossible de créer le fichier de sauvegarde : {}",
                    sauvegarde,
                    e);
        }
    }

    public boolean isCorrupt(File fichier) {
        boolean corrompu = !fichier.canRead();

        if (corrompu) {
            logger.warn("Le fichier de sauvegarde est illisible : {}", fichier);
        }

        return corrompu;
    }

    // --- Fin domaine Chargement ---
}
