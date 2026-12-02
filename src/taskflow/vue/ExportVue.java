package taskflow.vue;

import java.nio.file.Path;

/** Affichage et saisie pour l'exportation des tâches en .xlsx. */
public class ExportVue {

    private final Console console;

    public ExportVue(Console console) {
        this.console = console;
    }

    /** Demande si l'utilisateur veut exporter. */
    public boolean demanderConfirmation() {
        while (true) {
            String reponse = console.lire("Exporter les tâches en .xlsx ? (0=Oui/1=Non)")   // ADAPT: your Console's input method
                    .strip().toUpperCase();
            if (reponse.equals("0")) return true;
            if (reponse.equals("1")) return false;
            console.afficher("Réponse invalide : tapez 0 ou 1.");
        }
    }

    /** Demande le nom du fichier. Une réponse vide donne un nom automatique. */
    public String demanderNom() {
        return console.lire("Nom du fichier (Entrée = nom automatique)");           // ADAPT
    }

    public void afficherSucces(Path fichier) {
        console.afficher("Exporté vers " + fichier.toAbsolutePath());
    }

    public void afficherErreur(String message) {
        console.afficher("Exportation impossible : " + message);
    }

    public void afficherAucuneTache() {
        console.afficher("Aucune tâche à exporter.");
    }
}
