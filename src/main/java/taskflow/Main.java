package taskflow;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import taskflow.controleur.AfficherControleur;
import taskflow.controleur.DemarrageControleur;
import taskflow.controleur.MenuControleur;
import taskflow.controleur.MenuControleur.Entree;
import taskflow.controleur.TerminerControleur;
import taskflow.modele.Priorite;
import taskflow.modele.SaisieInvalideException;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheService;
import taskflow.persistance.FichierTacheRepository;
import taskflow.vue.AfficherVue;
import taskflow.vue.Console;
import taskflow.vue.DemarrageVue;
import taskflow.vue.TerminerVue;
import taskflow.controleur.AjoutControleur;
import taskflow.controleur.ExportControleur;
import taskflow.vue.AjoutVue;
import taskflow.controleur.GererEcheanceAction;
import taskflow.vue.EcheanceVue;
import taskflow.vue.ExportVue;
import taskflow.controleur.ModifierPrioriteControleur;
import taskflow.vue.ModifierPrioriteVue;
import taskflow.controleur.SauvegarderAction;
import taskflow.vue.SauvegardeVue;
import taskflow.vue.ExportVue;
import taskflow.controleur.ExportControleur;

public class Main {

    public static void main(String[] args) {

        Path chemin =cheminDesDonnees(args);
        FichierTacheRepository repository = new FichierTacheRepository(chemin);
        TacheService service = new TacheService(repository);
        Console console = new Console();
        DemarrageVue demarrageVue = new DemarrageVue(console);
        File sauvegarde = chemin.toFile();
        File dossier = sauvegarde.getParentFile();

        console.afficher("TASKFLOW — Gestion des tâches");

        if (List.of(args).contains("--demo")) {
            service.remplacer(tachesDeDemonstration());
            console.afficher("Mode démonstration : 2 tâches de test chargées.");
        } else {

            if (dossier !=null && !dossier.exists()){
                try{                

                    TacheService.creerDossier(dossier.toPath());

                }catch(IOException e){

                    System.err.println("Une erreur est survenue lors de la creation du dossier");

                    return;
                }
            }
            

            if(!sauvegarde.exists()){
                
                service.creerFichierVide(sauvegarde);
                
            }else if(service.estIllisible(sauvegarde)){
                System.err.println("Erreur: Le fichier de données est illisible. Démarrage interrompu");
                System.exit(1);                                

            }else{

                 service.chargerDepuis(sauvegarde.toPath());
                                                      
            }
                
        }


        List<Entree> entrees = new ArrayList<>();

        AjoutVue ajoutVue = new AjoutVue(console);

        AjoutControleur ajoutControleur =
        new AjoutControleur(service, ajoutVue);

        entrees.add(new Entree("Ajouter une tâche", ajoutControleur::ajouter));


        TerminerVue terminerVue = new TerminerVue(console);

        TerminerControleur terminerControleur =
                new TerminerControleur(service, terminerVue);

        entrees.add(new Entree("Marquer une tâche comme terminée", terminerControleur::terminer));
        AfficherVue afficherVue = new AfficherVue(console);

        AfficherControleur afficherControleur =
                new AfficherControleur(service, afficherVue);

        entrees.add(new Entree("Afficher les tâches", afficherControleur::afficher));

        ModifierPrioriteVue modifierPrioriteVue = new ModifierPrioriteVue(console);

        ModifierPrioriteControleur modifierPrioriteControleur =
                new ModifierPrioriteControleur(service, modifierPrioriteVue);

        entrees.add(new Entree("Modifier la priorité d'une tâche", modifierPrioriteControleur::modifier));

        EcheanceVue echeanceVue = new EcheanceVue(console);
        GererEcheanceAction gererEcheanceAction =
                new GererEcheanceAction(service, echeanceVue);

        entrees.add(new Entree(
                "Gérer une échéance",
                gererEcheanceAction::gerer
        ));

        SauvegarderAction sauvegarderAction = new SauvegarderAction(service, new SauvegardeVue(console));
        entrees.add(new Entree("Sauvegarder les tâches", sauvegarderAction::sauvegarder));


        ExportVue exportVue = new ExportVue(console);

        ExportControleur exportControleur = new ExportControleur(service, exportVue);

        entrees.add(new Entree("Exporter en .xlsx", exportControleur::executer));

        new MenuControleur(console, entrees).lancer();
    }

    private static Path cheminDesDonnees(String[] args) {
        for (String argument : args) {
            if (!argument.equals("--demo")) {
                return Path.of(argument);
            }
        }
        return Path.of("Sauvegarde.txt");
    }

    private static List<Tache> tachesDeDemonstration() {
        try {
            return List.of(
                    new Tache(1, "Vérifier la sauvegarde du serveur", Priorite.ELEVEE,
                            LocalDate.of(2026, 10, 5), Statut.TERMINEE),
                    new Tache(2, "Mettre à jour le guide utilisateur", Priorite.NORMALE, null, Statut.A_FAIRE));
        } catch (SaisieInvalideException e) {
            throw new IllegalStateException("Les tâches de démonstration doivent être valides.", e);
        }
    }
}
