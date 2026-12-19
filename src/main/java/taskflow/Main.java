
package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import taskflow.configuration.Configuration;
import taskflow.controleur.AfficherControleur;
import taskflow.controleur.AjoutControleur;
import taskflow.controleur.DemarrageControleur;
import taskflow.controleur.ExportControleur;
import taskflow.controleur.GererEcheanceAction;
import taskflow.controleur.MenuControleur;
import taskflow.controleur.MenuControleur.Entree;
import taskflow.controleur.ModifierPrioriteControleur;
import taskflow.controleur.ResumeControleur;
import taskflow.controleur.SauvegarderAction;
import taskflow.controleur.TerminerControleur;
import taskflow.modele.Priorite;
import taskflow.modele.SaisieInvalideException;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheService;
import taskflow.persistance.FichierTacheRepository;
import taskflow.vue.AfficherVue;
import taskflow.vue.AjoutVue;
import taskflow.vue.Console;
import taskflow.vue.DemarrageVue;
import taskflow.vue.EcheanceVue;
import taskflow.vue.ExportVue;
import taskflow.vue.ModifierPrioriteVue;
import taskflow.vue.ResumeVue;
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

        Configuration configuration;

        try {
            configuration = Configuration.charger(
                    System.getenv(), System.getProperties());

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Erreur de configuration : " + e.getMessage());
            System.exit(1);
            return;
        }

        var chemin = configuration.donnees();

        // Préserver la compatibilité avec le chemin fourni en argument.
        if (estVide(System.getProperty("taskflow.donnees"))
                && estVide(System.getenv("TASKFLOW_DONNEES"))
                && List.of(args).stream().anyMatch(a -> !a.equals("--demo"))) {
            chemin = cheminDesDonnees(args);
        }

        var repository = new FichierTacheRepository(chemin);
        var service = new TacheService(repository);

        var console = new Console();
        var demarrageVue = new DemarrageVue(console);

        console.afficher("TASKFLOW — Gestion des tâches");

        // Mode de démonstration
        if (List.of(args).contains("--demo")) {

            service.remplacer(tachesDeDemonstration());

            console.afficher(
                    "Mode de démonstration : 2 tâches de test chargées.");

            logger.info("Mode de démonstration activé.");

        } else {

            DemarrageControleur demarrage =
                    new DemarrageControleur(
                            repository,
                            service,
                            demarrageVue,
                            chemin.toFile());

            DemarrageControleur.Resultat resultat =
                    demarrage.demarrer();

            if (resultat == DemarrageControleur.Resultat.ARRETER) {
                logger.info("Arrêt de l'application TaskFlow.");
                return;
            }

            if (resultat == DemarrageControleur.Resultat.ARRETER_EN_ERREUR) {
                logger.info("Arrêt de l'application TaskFlow.");
                System.exit(1);
                return;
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

        // Domaine Exportation
        ExportVue exportVue = new ExportVue(console);

        ExportControleur exportControleur =
                new ExportControleur(
                        service,
                        exportVue,
                        configuration.exports());

        entrees.add(new Entree(
                "Exporter en .xlsx",
                exportControleur::executer));

        // Domaine Résumé des tâches (US-17)
        ResumeVue resumeVue = new ResumeVue(console);

        ResumeControleur resumeControleur =
                new ResumeControleur(
                        service,
                        resumeVue,
                        configuration);

        entrees.add(new Entree(
                "Produire et envoyer le résumé des tâches",
                resumeControleur::executer));

        logger.info(
                "Menu TaskFlow initialisé avec {} entrées.",
                entrees.size());

        new MenuControleur(console, entrees).lancer();

        logger.info("Arrêt de l'application TaskFlow.");
    }

    /**
     * Indique si une valeur de configuration est absente ou vide.
     */
    private static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    /**
     * Détermine le chemin du fichier de données.
     */
    private static java.nio.file.Path cheminDesDonnees(String[] args) {

        for (String argument : args) {

            if (!argument.equals("--demo")) {
                return java.nio.file.Path.of(argument);
            }
        }

        return java.nio.file.Path.of("Sauvegarde.txt");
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
