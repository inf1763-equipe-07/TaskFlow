package taskflow.vue;

import taskflow.modele.Tache;

public class AjoutVue extends VueTache {

    public AjoutVue(Console console) {
        super(console);
    }

    public String demanderTitre() {
        afficherTitre("Ajouter une tâche");
        return lire("Titre (0 = Annuler) : ");
    }

    public String demanderPriorite() {
        return lire(
                "Priorité (Basse/Normale/Élevée, Entrée = Normale, 0 = Annuler) : ");
    }

    public String demanderEcheance() {
        return lire(
                "Échéance (AAAA-MM-JJ, Entrée = aucune, 0 = Annuler) : ");
    }

    public void afficherSucces(Tache tache) {
        super.afficherSucces("Tâche ajoutée avec succès.");
        afficherDetailsTache(tache);
    }

    @Override
    public void afficherErreur(String message) {
        super.afficherErreur(message);
    }
}