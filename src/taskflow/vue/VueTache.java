package taskflow.vue;

import taskflow.modele.Tache;

public abstract class VueTache extends Vue {

    protected VueTache(Console console) {
        super(console);
    }

    protected void afficherDetailsTache(Tache tache) {
        afficher("Identifiant : " + tache.id());
        afficher("Titre : " + tache.titre());
        afficher("Priorité : " + tache.priorite().libelle());
        afficher("Échéance : " +
                (tache.echeance() == null ? "Aucune" : tache.echeance()));
        afficher("Statut : " + tache.statut().libelle());
    }
}