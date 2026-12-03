package taskflow.controleur;

import java.io.File;
import java.io.IOException;
import java.nio.file.NoSuchFileException;

import taskflow.modele.TacheService;
import taskflow.persistance.FichierTacheRepository;
import taskflow.vue.DemarrageVue;

/**
 * Prépare le fichier de données au démarrage : crée le dossier et le fichier s'ils
 * n'existent pas, refuse un fichier illisible, sinon recharge les tâches.
 */
public class DemarrageControleur {

    /** Ce que Main doit faire après le démarrage. */
    public enum Resultat {
        CONTINUER,
        ARRETER,
        ARRETER_EN_ERREUR
    }

    private final FichierTacheRepository repository;
    private final TacheService service;
    private final DemarrageVue vue;
    private final File sauvegarde;

    public DemarrageControleur(FichierTacheRepository repository, TacheService service,
                               DemarrageVue vue, File sauvegarde) {
        this.repository = repository;
        this.service = service;
        this.vue = vue;
        this.sauvegarde = sauvegarde;
    }

    public Resultat demarrer() {
        File dossier = sauvegarde.getParentFile();

        if (dossier != null && !dossier.exists()) {
            try {
                FichierTacheRepository.creerDossier(dossier.toPath());
            } catch (IOException e) {
                vue.afficherErreurCreationDossier();
                return Resultat.ARRETER;
            }
        }

        if (!sauvegarde.exists()) {
            try {
                repository.creerFichierVide(sauvegarde);
                vue.afficherFichierCree();
            } catch (IOException e) {
                vue.afficherErreurCreationFichier();
            }
        } else if (repository.estIllisible(sauvegarde)) {
            vue.afficherFichierIllisible();
            return Resultat.ARRETER_EN_ERREUR;
        } else {
            try {
                service.chargerDepuis(sauvegarde.toPath());
                vue.afficherLignesIgnorees(repository.lignesIgnorees());
            } catch (NoSuchFileException e) {
                vue.afficherFichierInexistant();
            } catch (IOException e) {
                vue.afficherErreurLecture(e.getMessage());
            }
        }

        return Resultat.CONTINUER;
    }
}
