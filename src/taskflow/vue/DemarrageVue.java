package taskflow.vue;

import java.util.List;

/** Les messages affichés au démarrage, pendant la préparation du fichier de données. */
public class DemarrageVue extends Vue {

    private final Console console;

    public DemarrageVue(Console console) {
        super(console);
        this.console = console;
    }

    public void afficherErreurCreationDossier() {
        console.afficherSurErreur("Une erreur est survenue lors de la creation du dossier");
    }

    public void afficherFichierCree() {
        afficher("Aucun fichier de sauvegarde trouve, un nouveau a ete cree");
    }

    public void afficherErreurCreationFichier() {
        afficher("Une erreur s'est produite");
    }

    public void afficherFichierIllisible() {
        console.afficherSurErreur("Erreur: Le fichier de données est illisible. Démarrage interrompu");
    }

    public void afficherLignesIgnorees(List<String> lignes) {
        for (String ligne : lignes) {
            console.afficherSurErreur(ligne);
        }
    }

    public void afficherFichierInexistant() {
        afficher("Le fichier n'existe pas");
    }

    public void afficherErreurLecture(String detail) {
        afficher("Erreur de lecture : " + detail);
    }
}
