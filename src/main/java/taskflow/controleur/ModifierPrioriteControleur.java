package taskflow.controleur;
 
import java.util.Optional;

import java.util.OptionalInt;
 
import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
 
import taskflow.modele.Priorite;

import taskflow.modele.SaisieInvalideException;

import taskflow.modele.Tache;

import taskflow.modele.TacheService;

import taskflow.vue.ModifierPrioriteVue;
 
public class ModifierPrioriteControleur {
 
    private static final Logger logger =

            LoggerFactory.getLogger(ModifierPrioriteControleur.class);
 
    private final TacheService service;

    private final ModifierPrioriteVue vue;
 
    public ModifierPrioriteControleur(TacheService service, ModifierPrioriteVue vue) {

        this.service = service;

        this.vue = vue;

    }
 
    /** Cherche la tâche par son identifiant, puis change sa priorité si la saisie est valide. */

    public void modifier() {

        OptionalInt saisie = vue.demanderId();

        if (saisie.isEmpty()) {

            logger.warn("Modification de priorité refusée : identifiant non numérique.");

            vue.afficherIdentifiantInvalide();

            return;

        }
 
        int id = saisie.getAsInt();

        Optional<Tache> trouvee = service.trouver(id);

        if (trouvee.isEmpty()) {

            logger.warn("Modification de priorité refusée : identifiant inconnu {}.", id);

            vue.afficherIdentifiantInconnu(id);

            return;

        }
 
        Tache tache = trouvee.get();

        try {

            Priorite priorite = Priorite.depuisLibelle(vue.demanderPriorite());

            tache.changerPriorite(priorite);

            logger.info("Priorité de la tâche {} changée pour {}.", id, priorite);

            vue.afficherModifiee(tache);

        } catch (SaisieInvalideException e) {

            logger.warn("Priorité invalide refusée pour la tâche {}.", id);

            vue.afficherErreur(e.getMessage());

        }

    }

}
 