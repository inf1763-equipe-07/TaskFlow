
package taskflow.controleur;

import java.time.LocalDate;
import java.util.List;

import taskflow.configuration.Configuration;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheService;
import taskflow.vue.ResumeVue;

public class ResumeControleur {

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

            if (tache.echeance() != null
                    && tache.echeance().isBefore(aujourdHui)
                    && tache.statut() != Statut.TERMINEE) {

                enRetard++;
            }
        }

        String cle = configuration.rapportsCle();

        String cleMasquee = cle.substring(0, Math.min(4, cle.length()))
                + "****";

        vue.afficherResume(
                total,
                aFaire,
                terminees,
                enRetard,
                configuration.rapportsUrl(),
                cleMasquee);
    }
}
