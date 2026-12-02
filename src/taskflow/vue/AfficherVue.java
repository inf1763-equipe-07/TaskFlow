package taskflow.vue;

import java.util.List;
import taskflow.modele.Tache;

public class AfficherVue extends VueTache {

    public AfficherVue(Console console) {
        super(console);
    }

    public void afficherListe(List<Tache> taches) {
        afficherTitre("Liste des tâches");

        if (taches.isEmpty()) {
            afficher("Aucune tâche enregistrée.");
            return;
        }

        for (Tache tache : taches) {
            afficherDetailsTache(tache);
            afficher("");
        }
    }
}