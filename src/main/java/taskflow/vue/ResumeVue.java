
package taskflow.vue;

public class ResumeVue {

    private final Console console;

    public ResumeVue(Console console) {
        this.console = console;
    }

    public void afficherResume(
            int total,
            int aFaire,
            int terminees,
            int enRetard,
            String url,
            String cleMasquee) {

        console.afficher("");
        console.afficher("========== RESUME DES TACHES ==========");
        console.afficher("Nombre total de tâches : " + total);
        console.afficher("Tâches à faire : " + aFaire);
        console.afficher("Tâches terminées : " + terminees);
        console.afficher("Tâches en retard : " + enRetard);
        console.afficher("---------------------------------------");
        console.afficher("Service de rapports : " + url);
        console.afficher("Clé d'accès : " + cleMasquee);
        console.afficher("=======================================");
        console.afficher("");
        console.afficher("Envoi simulé : aucun appel réseau effectué.");
    }

    public void afficherErreur(String message) {
        console.afficherErreur(message);
    }
}
