
package taskflow;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import taskflow.controleur.AfficherControleur;
import taskflow.controleur.AjoutControleur;
import taskflow.controleur.GererEcheanceAction;
import taskflow.controleur.MenuControleur;
import taskflow.controleur.MenuControleur.Entree;
import taskflow.controleur.ModifierPrioriteControleur;
import taskflow.controleur.SauvegarderAction;
import taskflow.controleur.TerminerControleur;
import taskflow.modele.Priorite;
import taskflow.modele.SaisieInvalideException;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheRepository;
import taskflow.modele.TacheService;
import taskflow.persistance.FichierTacheRepository;
import taskflow.vue.AfficherVue;
import taskflow.vue.AjoutVue;
import taskflow.vue.Console;
import taskflow.vue.EcheanceVue;
import taskflow.vue.ModifierPrioriteVue;
import taskflow.vue.SauvegardeVue;
import taskflow.vue.TerminerVue;

/**
 * Point d'entrée de l'application TaskFlow.
 */
public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        logger.info("Démarrage de l'application TaskFlow.");

        Path chemin = cheminDesDonnees(args);

        TacheRepository repository =
                new FichierTacheRepository(chemin);

        TacheService service = new TacheService(repository);

        Console console = new Console();

        File sauvegarde = chemin.toFile();
        File dossier = sauvegarde.getParentFile();

        console.afficher("TASKFLOW — Gestion des tâches");

        // Mode démonstration
        if (List.of(args).contains("--demo")) {

            service.remplacer(tachesDeDemonstration());

            console.afficher(
                    "Mode démonstration : 2 tâches de test chargées.");

            logger.info("Mode démonstration activé.");

        } else {

            // Création du dossier si nécessaire
            if (dossier != null && !dossier.exists()) {

                try {
                    TacheService.newDir(dossier.toPath());

                } catch (IOException e) {

                    logger.error(
                            "Impossible de créer le dossier : {}",
                            dossier,
                            e);

                    console.afficherErreur(
                            "Impossible de créer le dossier : "
                                    + dossier);

                    logger.info("Arrêt de l'application TaskFlow.");
                    return;
                }
            }

            // Vérification du fichier de sauvegarde
            if (!sauvegarde.exists()) {

                service.newFichier(sauvegarde, console::afficher);

            } else if (service.isCorrupt(sauvegarde)) {

                logger.error(
                        "Démarrage interrompu : fichier de données illisible : {}",
                        sauvegarde);

                console.afficherErreur(
                        "Le fichier de données est illisible. "
                                + "Démarrage interrompu.");

                logger.info("Arrêt de l'application TaskFlow.");
                System.exit(1);
                return;

            } else {

                service.chargement(
                        sauvegarde.toPath(),
                        console::afficher);
            }
        }

        // Construction du menu
        List<Entree> entrees = new ArrayList<>();

        // Domaine Ajout
        AjoutVue ajoutVue = new AjoutVue(console);

        AjoutControleur ajoutControleur =
                new AjoutControleur(service, ajoutVue);

        entrees.add(new Entree(
                "Ajouter une tâche",
                ajoutControleur::ajouter));

        // Domaine Consultation et modification
        TerminerVue terminerVue = new TerminerVue(console);

        TerminerControleur terminerControleur =
                new TerminerControleur(service, terminerVue);

        entrees.add(new Entree(
                "Marquer une tâche comme terminée",
                terminerControleur::terminer));

        AfficherVue afficherVue = new AfficherVue(console);

        AfficherControleur afficherControleur =
                new AfficherControleur(service, afficherVue);

        entrees.add(new Entree(
                "Afficher les tâches",
                afficherControleur::afficher));

        ModifierPrioriteVue modifierPrioriteVue =
                new ModifierPrioriteVue(console);

        ModifierPrioriteControleur modifierPrioriteControleur =
                new ModifierPrioriteControleur(
                        service,
                        modifierPrioriteVue);

        entrees.add(new Entree(
                "Modifier la priorité d'une tâche",
                modifierPrioriteControleur::modifier));

        // Domaine Échéance
        EcheanceVue echeanceVue = new EcheanceVue(console);

        GererEcheanceAction gererEcheanceAction =
                new GererEcheanceAction(service, echeanceVue);

        entrees.add(new Entree(
                "Gérer une échéance",
                gererEcheanceAction::gerer));

        // Domaine Sauvegarde
        SauvegarderAction sauvegarderAction =
                new SauvegarderAction(
                        service,
                        new SauvegardeVue(console));

        entrees.add(new Entree(
                "Sauvegarder les tâches",
                sauvegarderAction::sauvegarder));

        logger.info(
                "Menu TaskFlow initialisé avec {} entrées.",
                entrees.size());

        new MenuControleur(console, entrees).lancer();

        logger.info("Arrêt de l'application TaskFlow.");
    }

    /**
     * Détermine le chemin du fichier de données.
     */
    private static Path cheminDesDonnees(String[] args) {

        for (String argument : args) {

            if (!argument.equals("--demo")) {
                return Path.of(argument);
            }
        }

        return Path.of("Sauvegarde.txt");
    }

    /**
     * Les deux tâches de démonstration.
     */
    private static List<Tache> tachesDeDemonstration() {

        try {

            return List.of(
                    new Tache(
                            1,
                            "Vérifier la sauvegarde du serveur",
                            Priorite.ELEVEE,
                            LocalDate.of(2026, 10, 5),
                            Statut.TERMINEE),

                    new Tache(
                            2,
                            "Mettre à jour le guide utilisateur",
                            Priorite.NORMALE,
                            null,
                            Statut.A_FAIRE)
            );

        } catch (SaisieInvalideException e) {

            throw new IllegalStateException(
                    "Les tâches de démonstration doivent être valides.",
                    e);
        }
    }
}
