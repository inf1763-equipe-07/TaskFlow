
package taskflow.vue;

import java.util.OptionalInt;

public abstract class Vue {

    private final Console console;

    protected Vue(Console console) {
        this.console = console;
    }

    protected void afficher(String texte) {
        console.afficher(texte);
    }

    protected void afficherTitre(String titre) {
        console.afficherTitre(titre);
    }

    protected void afficherErreur(String message) {
        console.afficherErreur(message);
    }

    protected void afficherSucces(String message) {
        console.afficherSucces(message);
    }

    protected String lire(String invite) {
        return console.lire(invite);
    }

    protected OptionalInt lireEntier(String invite) {
        return console.lireEntier(invite);
    }

    /** Affiche un message lorsque l'identifiant saisi n'est pas valide. */
    public void afficherIdentifiantInvalide() {
        afficherErreur("l'identifiant doit être un nombre entier.");
    }

    /** Affiche un message lorsque la tâche correspondant à l'identifiant n'existe pas. */
    public void afficherIdentifiantInconnu(int id) {
        afficherErreur("aucune tâche avec l'identifiant " + id + ".");
    }
}
