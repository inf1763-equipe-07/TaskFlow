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
}
