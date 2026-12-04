package taskflow.controleur;
 
import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
 
import taskflow.modele.SaisieInvalideException;

import taskflow.modele.Tache;

import taskflow.modele.TacheService;

import taskflow.vue.EcheanceVue;
 
public class GererEcheanceAction {
 
    private static final Logger logger =

            LoggerFactory.getLogger(GererEcheanceAction.class);
 
    private final TacheService service;

    private final EcheanceVue vue;
 
    public GererEcheanceAction(TacheService service, EcheanceVue vue) {

        this.service = service;

        this.vue = vue;

    }
 
    public void gerer() {

        String texteIdentifiant = vue.demanderIdentifiant();
 
        final int id;

        try {

            id = Integer.parseInt(texteIdentifiant);

            if (id <= 0) {

                logger.warn("Gestion d'échéance refusée : identifiant {} non positif.", id);

                vue.afficherErreur(

                        "l'identifiant doit être un entier positif.");

                return;

            }

        } catch (NumberFormatException e) {

            logger.warn("Gestion d'échéance refusée : identifiant non numérique.");

            vue.afficherErreur(

                    "l'identifiant doit contenir uniquement un nombre valide.");

            return;

        }
 
        Tache tache = service.trouver(id).orElse(null);
 
        if (tache == null) {

            logger.warn("Gestion d'échéance refusée : identifiant inconnu {}.", id);

            vue.afficherErreur(

                    "aucune tâche ne possède cet identifiant.");

            return;

        }
 
        String action = vue.demanderAction(tache);
 
        switch (action) {

            case "1":

                definirEcheance(tache);

                break;
 
            case "2":

                tache.retirerEcheance();

                logger.info("Échéance retirée pour la tâche {}.", id);

                vue.afficherRetraitSucces(tache);

                break;
 
            case "0":

                // Annulation : aucune modification.

                break;
 
            default:

                logger.warn("Gestion d'échéance : choix invalide pour la tâche {}.", id);

                vue.afficherErreur(

                        "choix invalide. Sélectionnez 1, 2 ou 0.");

                break;

        }

    }
 
    private void definirEcheance(Tache tache) {

        String texteDate = vue.demanderDate();
 
        try {

            tache.definirEcheance(texteDate);

            logger.info("Échéance définie pour la tâche {}.", tache.id());

            vue.afficherSucces(tache);

        } catch (SaisieInvalideException e) {

            logger.warn("Date d'échéance refusée pour la tâche {}.", tache.id());

            vue.afficherErreur(e.getMessage());

        }

    }

}
 