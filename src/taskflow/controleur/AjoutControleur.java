package taskflow.controleur;

import taskflow.modele.Tache;
import taskflow.modele.TacheService;
import taskflow.modele.SaisieInvalideException;
import taskflow.vue.AjoutVue;

public class AjoutControleur {

    private final TacheService service;
    private final AjoutVue vue;

    public AjoutControleur(TacheService service, AjoutVue vue) {
        this.service = service;
        this.vue = vue;
    }

    public void ajouter() {
        
        String titre = demanderTitreValide();

        if (titre == null) {
            return;
        }

        String prioriteSaisie = demanderPrioriteValidee();

        if (prioriteSaisie == null) {
            return;
        }

        saisirEcheanceEtCreer(titre, prioriteSaisie);
    }

    private String demanderTitreValide() {
        String titre = vue.demanderTitre();

        while (true) {
            if ("0".equals(titre.trim())) {
                return null;
            }

            try {
                service.validerTitre(titre);
                return titre;
            } catch (SaisieInvalideException e) {
                vue.afficherErreur(e.getMessage());
                titre = vue.demanderTitre();
            }
        }
    }
   
    private String demanderPrioriteValidee() {
        String prioriteSaisie = vue.demanderPriorite();

        while (true) {
            if ("0".equals(prioriteSaisie.trim())) {
                return null;
            }

            try {
                service.interpreterPriorite(prioriteSaisie);
                return prioriteSaisie;
            } catch (SaisieInvalideException e) {
                vue.afficherErreur(e.getMessage());
                prioriteSaisie = vue.demanderPriorite();
            }
        }
    }

    private void saisirEcheanceEtCreer(String titre, String prioriteSaisie) {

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