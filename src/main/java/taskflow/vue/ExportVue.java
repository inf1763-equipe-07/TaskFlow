package taskflow.vue;
 
import java.nio.file.Path;
 
public class ExportVue {
 
    private final Console console;
 
    public ExportVue(Console console) {
        this.console = console;
    }
 
    public boolean demanderConfirmation() {
        while (true) {
            String reponse = console.lire("Exporter les tâches en .xlsx ? (1 = Oui, 0 = Annuler) : ")
                    .strip();
            if (reponse.equals("1")) return true;
            if (reponse.equals("0")) return false;
            console.afficher("Réponse invalide : tapez 1 ou 0.");
        }
    }
 
    public String demanderNom() {
        return console.lire("Nom du fichier (Entrée = nom automatique) : ");
    }
 
    public void afficherSucces(Path fichier) {
        console.afficher("Tâches exportées dans " + fichier + ".");
    }
    
    public void afficherAucuneTache() {
    console.afficher("Aucune tâche à exporter.");
    }
     
    public void afficherErreur(Path dossier) {
        console.afficherErreur("impossible d'exporter les tâches dans le dossier " + dossier
                + ". Vérifiez que ce dossier est accessible et que le fichier n'est pas ouvert dans Excel.");
    }
}