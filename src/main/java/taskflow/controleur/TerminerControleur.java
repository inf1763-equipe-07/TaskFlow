
package taskflow.controleur;

import java.util.Optional;
import java.util.OptionalInt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheService;
import taskflow.vue.TerminerVue;

public class TerminerControleur {

    private static final Logger logger =
            LoggerFactory.getLogger(TerminerControleur.class);

    private final TacheService service;
    private final TerminerVue vue;

    public TerminerControleur(TacheService service, TerminerVue vue) {
        this.service = service;
        this.vue = vue;
    }

    public void terminer() {

        OptionalInt saisie = vue.demanderId();

        if (saisie.isEmpty()) {
            logger.warn("Tentative de terminer une tâche avec un identifiant invalide.");
            vue.afficherIdentifiantInvalide();
            return;
        }

        int id = saisie.getAsInt();

        Optional<Tache> trouvee = service.trouver(id);

        if (trouvee.isEmpty()) {
            logger.warn("Identifiant de tâche inconnu : {}.", id);
            vue.afficherIdentifiantInconnu(id);
            return;
        }

        Tache tache = trouvee.get();

        if (tache.statut() == Statut.TERMINEE) {
            logger.warn("La tâche {} est déjà terminée.", id);
            vue.afficherDejaTerminee(id);
            return;
        }

        tache.terminer();

        logger.info("Tâche {} marquée comme terminée.", id);

        vue.afficherTerminee(tache);
    }
}
