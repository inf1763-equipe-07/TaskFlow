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
import java.util.function.Consumer;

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

    public void remplacer(List<Tache> nouvelles) {
        List<Tache> copie = List.copyOf(nouvelles);

        taches.clear();
        taches.addAll(copie);

        prochainId = taches.stream()
                .mapToInt(Tache::id)
                .max()
                .orElse(0) + 1;
    }

    private int prendreProchainId() {
        return prochainId++;
    }

    // --- Domaine Ajout ---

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
        return nouvelle;
    }

    // --- Domaine Sauvegarde ---

    public void sauvegarder() throws IOException {
        repository.sauvegarder(lister());

        logger.info(
                "Sauvegarde effectuée : {} tâche(s)",
                taches.size());
    }

    // --- Domaine Chargement ---

    public static List<Tache> charger(Path sauvegarde)
            throws IOException {
        return charger(sauvegarde, message -> { });
    }

    /**
     * Charge les tâches et transmet les messages destinés à l'utilisateur.
     */
    private static List<Tache> charger(
            Path sauvegarde,
            Consumer<String> messageUtilisateur)
            throws IOException {

        List<String> lignes = Files.readAllLines(
                sauvegarde,
                StandardCharsets.UTF_8);

        List<Tache> resultat = new ArrayList<>();

        for (int i = 0; i < lignes.size(); i++) {

            String ligne = lignes.get(i).trim();

            if (ligne.isEmpty()) {
                continue;
            }

            String[] champs = ligne.split(";", 5);

            if (champs.length < 5) {

                String message =
                        "Ligne " + (i + 1)
                                + " ignorée : nombre de champs insuffisant.";

                logger.error(message);
                messageUtilisateur.accept(message);
                continue;
            }

            try {

                resultat.add(parserLigne(champs));

            } catch (Exception e) {

                String message =
                        "Ligne " + (i + 1)
                                + " ignorée : " + e.getMessage();

                logger.error(message, e);
                messageUtilisateur.accept(message);
            }
        }

        logger.info(
                "{} tâche(s) chargée(s) depuis {}",
                resultat.size(),
                sauvegarde);

        return resultat;
    }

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

        return new Tache(
                id,
                titre,
                priorite,
                echeance,
                statut);
    }

    /**
     * Charge le fichier et conserve les messages destinés à l'utilisateur.
     */
    public void chargement(Path sauvegarde) {
        chargement(sauvegarde, message -> { });
    }

    public void chargement(
            Path sauvegarde,
            Consumer<String> messageUtilisateur) {

        try {

            remplacer(charger(sauvegarde, messageUtilisateur));

        } catch (NoSuchFileException e) {

            String message =
                    "Le fichier de sauvegarde n'existe pas : "
                            + sauvegarde;

            logger.warn(message);
            messageUtilisateur.accept(message);

        } catch (IOException e) {

            String message =
                    "Erreur lors de la lecture du fichier : "
                            + sauvegarde;

            logger.error(message, e);
            messageUtilisateur.accept(message);
        }
    }

    public static Path newDir(Path dossier) throws IOException {
        return Files.createDirectories(dossier);
    }

    /**
     * Crée le fichier de sauvegarde et informe l'utilisateur du résultat.
     */
    public void newFichier(File sauvegarde) {
        newFichier(sauvegarde, message -> { });
    }

    public void newFichier(
            File sauvegarde,
            Consumer<String> messageUtilisateur) {

        try {

            boolean cree = sauvegarde.createNewFile();

            if (cree) {

                String message =
                        "Nouveau fichier de sauvegarde créé : "
                                + sauvegarde;

                logger.info(message);
                messageUtilisateur.accept(message);

            } else {

                String message =
                        "Le fichier de sauvegarde existe déjà : "
                                + sauvegarde;

                logger.info(message);
                messageUtilisateur.accept(message);
            }

        } catch (IOException e) {

            String message =
                    "Impossible de créer le fichier de sauvegarde : "
                            + sauvegarde;

            logger.error(message, e);
            messageUtilisateur.accept("Erreur : " + message);
        }
    }

    public boolean isCorrupt(File fichier) {

        boolean corrompu = !fichier.canRead();

        if (corrompu) {
            logger.error(
                    "Le fichier de sauvegarde est illisible : {}",
                    fichier);
        }

        return corrompu;
    }

    // --- Fin domaine Chargement ---
}
