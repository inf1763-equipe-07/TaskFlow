
package taskflow.persistance;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import taskflow.modele.Priorite;
import taskflow.modele.SaisieInvalideException;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheRepository;

public class FichierTacheRepository implements TacheRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(FichierTacheRepository.class);

    // Sépare les champs : id;priorite;echeance;statut;titre
    private static final String SEPARATEUR = ";";

    // Le titre est le dernier champ et peut contenir des « ; »
    private static final int NB_CHAMPS = 5;

    // Emplacement du fichier de données
    private final Path chemin;

    // Lignes ignorées lors du dernier chargement
    private final List<String> lignesIgnorees = new ArrayList<>();

    public FichierTacheRepository(Path chemin) {
        this.chemin = chemin;
    }

    @Override
    public void sauvegarder(List<Tache> taches) throws IOException {

        String texte = serialiserTaches(taches);

        try {
            Files.createDirectories(
                    chemin.toAbsolutePath().getParent());

            Files.writeString(
                    chemin,
                    texte,
                    StandardCharsets.UTF_8);

            logger.info(
                    "Sauvegarde réussie : {} tâche(s) dans {}",
                    taches.size(),
                    chemin);

        } catch (AccessDeniedException e) {

            logger.error(
                    "Accès refusé lors de la sauvegarde dans {}",
                    chemin,
                    e);

            throw new IOException(
                    "accès refusé à « " + e.getFile() + " »", e);

        } catch (FileAlreadyExistsException e) {

            logger.error(
                    "Impossible de créer le dossier de sauvegarde : {}",
                    e.getFile(),
                    e);

            throw new IOException(
                    "« " + e.getFile()
                            + " » est un fichier et non un dossier",
                    e);

        } catch (IOException e) {

            logger.error(
                    "Échec de la sauvegarde du fichier {}",
                    chemin,
                    e);

            throw new IOException(
                    "le fichier « " + chemin
                            + " » n'a pas pu être écrit",
                    e);
        }
    }

    private static String versLigne(Tache tache) {

        String echeance = tache.echeance() == null
                ? ""
                : tache.echeance().toString();

        return String.join(
                SEPARATEUR,
                String.valueOf(tache.id()),
                tache.priorite().name(),
                echeance,
                tache.statut().name(),
                tache.titre());
    }

    @Override
    public List<Tache> charger(Path sauvegarde) throws IOException {

        List<String> lignes;

        try {
            lignes = Files.readAllLines(
                    sauvegarde,
                    StandardCharsets.UTF_8);

        } catch (IOException e) {

            logger.error(
                    "Impossible de lire le fichier de sauvegarde : {}",
                    sauvegarde,
                    e);

            throw e;
        }

        List<Tache> resultat = new ArrayList<>();
        Set<Integer> identifiants = new HashSet<>();
        lignesIgnorees.clear();

        for (int i = 0; i < lignes.size(); i++) {

            String ligne = lignes.get(i).trim();

            if (ligne.isEmpty()) {
                continue;
            }

            String[] champs = ligne.split(SEPARATEUR, NB_CHAMPS);

            if (champs.length < NB_CHAMPS) {

                String message =
                        "Ligne " + (i + 1) + " ignorée";

                lignesIgnorees.add(message);

                logger.error(
                        "Ligne {} ignorée : nombre de champs insuffisant",
                        i + 1);

                continue;
            }

            try {

                Tache tache = parserLigne(champs);

                if (identifiants.add(tache.id())) {
                    resultat.add(tache);
                } else {

                    String message =
                            "Ligne " + (i + 1)
                                    + " ignorée (identifiant " + tache.id()
                                    + " en double)";

                    lignesIgnorees.add(message);

                    logger.error(
                            "Ligne {} ignorée : identifiant {} en double.",
                            i + 1,
                            tache.id());
                }

            } catch (Exception e) {

                String message =
                        "Ligne " + (i + 1)
                                + " ignorée (" + e.getMessage() + ")";

                lignesIgnorees.add(message);

                logger.error(
                        "Ligne {} ignorée : ligne mal formée ({}).",
                        i + 1,
                        e.getClass().getName());
            }
        }

        logger.info(
                "Chargement terminé : {} tâche(s) chargée(s) depuis {}",
                resultat.size(),
                sauvegarde);

        return resultat;
    }

    /**
     * Convertit les champs d'une ligne en objet Tache.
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

        return new Tache(
                id,
                titre,
                priorite,
                echeance,
                statut);
    }

    private static String serialiserTaches(List<Tache> taches) {

        StringBuilder texte = new StringBuilder();

        for (Tache tache : taches) {
            texte.append(versLigne(tache)).append('\n');
        }

        return texte.toString();
    }

    /**
     * Retourne les lignes ignorées lors du dernier chargement.
     */
    public List<String> lignesIgnorees() {
        return List.copyOf(lignesIgnorees);
    }

    public static Path creerDossier(Path dossier) throws IOException {

        try {

            Path resultat = Files.createDirectories(dossier);

            logger.info(
                    "Dossier de sauvegarde vérifié ou créé : {}",
                    resultat);

            return resultat;

        } catch (IOException e) {

            logger.error(
                    "Impossible de créer le dossier : {}",
                    dossier,
                    e);

            throw e;
        }
    }

    public void creerFichierVide(File sauvegarde) throws IOException {

        try {

            boolean cree = sauvegarde.createNewFile();

            if (cree) {
                logger.info(
                        "Nouveau fichier de sauvegarde créé : {}",
                        sauvegarde);
            } else {
                logger.info(
                        "Le fichier de sauvegarde existe déjà : {}",
                        sauvegarde);
            }

        } catch (IOException e) {

            logger.error(
                    "Impossible de créer le fichier de sauvegarde : {}",
                    sauvegarde,
                    e);

            throw e;
        }
    }

    public boolean estIllisible(File fichier) {

        boolean illisible = !fichier.canRead();

        if (illisible) {
            logger.error(
                    "Le fichier de sauvegarde est illisible : {}",
                    fichier);
        }

        return illisible;
    }
}
