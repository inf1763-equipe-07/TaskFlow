package taskflow.controleur;

import taskflow.modele.TacheService;
import taskflow.vue.AfficherVue;

public class AfficherControleur {

    private final TacheService service;
    private final AfficherVue vue;

    public AfficherControleur(TacheService service, AfficherVue vue) {
        this.service = service;
        this.vue = vue;
    }

    public void afficher() {
        vue.afficherListe(service.lister());
    }
}
