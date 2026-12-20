
package taskflow.controleur;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import taskflow.configuration.Configuration;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheService;
import taskflow.vue.ResumeVue;

public class ResumeControleur {

    private static final Logger logger =
            LoggerFactory.getLogger(ResumeControleur.class);

    private final TacheService service;
    private final ResumeVue vue;
    private final Configuration configuration;

    public ResumeControleur(
            TacheService service,
            ResumeVue vue,
            Configuration configuration) {

        this.service = service;
        this.vue = vue;
        this.configuration = configuration;
    }

    public void executer() {

        try {
            List<Tache> taches = service.lister();

            int total = taches.size();
            int aFaire = 0;
            int terminees = 0;
            int enRetard = 0;

            LocalDate aujourdHui = LocalDate.now();

            for (Tache tache : taches) {

                if (tache.statut() == Statut.A_FAIRE) {
                    aFaire++;
                }

                if (tache.statut() == Statut.TERMINEE) {
                    terminees++;
                }

                if (tache.estEnRetard(aujourdHui)) {
                    enRetard++;
                }
            }

            String cle = configuration.rapportsCle();

            String cleMasquee =
                    cle.substring(0, Math.min(4, cle.length())) + "****";

            vue.afficherResume(
                    total,
                    aFaire,
                    terminees,
                    enRetard,
                    configuration.rapportsUrl(),
                    cleMasquee
            );

            logger.info("Résumé des tâches affiché avec succès.");

        } catch (RuntimeException e) {

            vue.afficherErreur(
                    "Impossible de produire le résumé des tâches."
            );

            logger.error(
                    "Échec de la production du résumé des tâches.",
                    e
            );
        }
    }
}
