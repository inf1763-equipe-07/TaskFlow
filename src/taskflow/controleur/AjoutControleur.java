
package taskflow.controleur;

import taskflow.modele.Tache;
import taskflow.modele.TacheService;
import taskflow.modele.SaisieInvalideException;
import taskflow.vue.AjoutVue;
import taskflow.modele.Priorite;

public class AjoutControleur {

    private final TacheService service;
    private final AjoutVue vue;

    public AjoutControleur(TacheService service, AjoutVue vue) {
        this.service = service;
        this.vue = vue;
    }
    public void ajouter() {
        
        String titre = vue.demanderTitre();

        while (true) {
            if ("0".equals(titre.trim())) {
                return;
            }

            try {
                service.validerTitre(titre);
                break;
            } catch (SaisieInvalideException e) {
                vue.afficherErreur(e.getMessage());
                titre = vue.demanderTitre();
            }
        }

        
        String prioriteSaisie = vue.demanderPriorite();

        while (true) {
            if ("0".equals(prioriteSaisie.trim())) {
                return;
            }

            try {
                service.interpreterPriorite(prioriteSaisie);
                break;
            } catch (SaisieInvalideException e) {
                vue.afficherErreur(e.getMessage());
                prioriteSaisie = vue.demanderPriorite();
            }
        }

        String echeanceSaisie = vue.demanderEcheance();
        java.time.LocalDate echeance;

        while (true) {
            if ("0".equals(echeanceSaisie.trim())) {
                return;
            }

            try {
                echeance = service.interpreterEcheance(echeanceSaisie);
                break;
            } catch (SaisieInvalideException e) {
                vue.afficherErreur(e.getMessage());
                echeanceSaisie = vue.demanderEcheance();
            }
        }
       
        try {
            Tache nouvelle = service.ajouter(titre, prioriteSaisie, echeance);
            vue.afficherSucces(nouvelle);
        } catch (SaisieInvalideException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

}
