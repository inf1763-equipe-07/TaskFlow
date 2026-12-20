
package taskflow.controleur;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import taskflow.configuration.Configuration;
import taskflow.modele.Priorite;
import taskflow.modele.SaisieInvalideException;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheRepository;
import taskflow.modele.TacheService;
import taskflow.vue.Console;
import taskflow.vue.ResumeVue;

class ResumeControleurTest {

    @Test
    @DisplayName("Compter les tâches par statut")
    void devraitCompterLesTachesParStatut() throws Exception {

        // Arrange
        List<Tache> taches = List.of(
                creerTache(1, Statut.A_FAIRE, null),
                creerTache(2, Statut.A_FAIRE, null),
                creerTache(3, Statut.TERMINEE, null)
        );

        // Act
        String affichage = obtenirAffichage(taches, "ABCD1234");

        // Assert
        assertAll(
                () -> assertTrue(affichage.contains(
                        "Nombre total de tâches : 3")),
                () -> assertTrue(affichage.contains(
                        "Tâches à faire : 2")),
                () -> assertTrue(affichage.contains(
                        "Tâches terminées : 1"))
        );
    }

    @Test
    @DisplayName("Compter les tâches en retard")
    void devraitCompterLesTachesEnRetard() throws Exception {

        // Arrange
        List<Tache> taches = List.of(
                creerTache(
                        1, Statut.A_FAIRE,
                        LocalDate.now().minusDays(3)),
                creerTache(
                        2, Statut.A_FAIRE,
                        LocalDate.now().plusDays(5)),
                creerTache(
                        3, Statut.A_FAIRE, null)
        );

        // Act
        String affichage = obtenirAffichage(taches, "ABCD1234");

        // Assert
        assertTrue(affichage.contains("Tâches en retard : 1"));
    }

    @Test
    @DisplayName("Ne pas compter une tâche terminée comme étant en retard")
    void neDevraitPasCompterUneTacheTermineeEnRetard()
            throws Exception {

        // Arrange
        List<Tache> taches = List.of(
                creerTache(
                        1, Statut.TERMINEE,
                        LocalDate.now().minusDays(5))
        );

        // Act
        String affichage = obtenirAffichage(taches, "ABCD1234");

        // Assert
        assertTrue(affichage.contains("Tâches en retard : 0"));
    }

    @Test
    @DisplayName("Ne pas compter une tâche dont l'échéance est aujourd'hui")
    void neDevraitPasCompterUneTacheAvecEcheanceAujourdhui()
            throws Exception {

        // Arrange
        List<Tache> taches = List.of(
                creerTache(
                        1, Statut.A_FAIRE,
                        LocalDate.now())
        );

        // Act
        String affichage = obtenirAffichage(taches, "ABCD1234");

        // Assert
        assertTrue(affichage.contains("Tâches en retard : 0"));
    }

    @Test
    @DisplayName("Masquer la clé d'accès au service de rapports")
    void devraitMasquerLaCleAcces() throws Exception {

        // Arrange
        String cle = "ABCD1234";

        // Act
        String affichage = obtenirAffichage(List.of(), cle);

        // Assert
        assertAll(
                () -> assertTrue(affichage.contains(
                        "Clé d'accès : ABCD****")),
                () -> assertFalse(affichage.contains(cle))
        );
    }

    @Test
    @DisplayName("Afficher zéro pour une liste de tâches vide")
    void devraitAfficherZeroPourUneListeVide() throws Exception {

        // Arrange
        List<Tache> taches = List.of();

        // Act
        String affichage = obtenirAffichage(taches, "ABCD1234");

        // Assert
        assertAll(
                () -> assertTrue(affichage.contains(
                        "Nombre total de tâches : 0")),
                () -> assertTrue(affichage.contains(
                        "Tâches à faire : 0")),
                () -> assertTrue(affichage.contains(
                        "Tâches terminées : 0")),
                () -> assertTrue(affichage.contains(
                        "Tâches en retard : 0"))
        );
    }

    @Test
    @DisplayName("Afficher une erreur si la production du résumé échoue")
    void devraitAfficherUneErreurSiLaProductionDuResumeEchoue()
            throws Exception {

        // Arrange
        TacheRepository repository = creerRepository();

        TacheService service = new TacheService(repository) {
            @Override
            public List<Tache> lister() {
                throw new IllegalStateException(
                        "Erreur simulée pendant la récupération des tâches.");
            }
        };

        Configuration configuration = creerConfiguration("ABCD1234");

        // Act
        String affichage = obtenirAffichage(service, configuration);

        // Assert
        assertAll(
                () -> assertTrue(affichage.contains(
                        "Erreur : Impossible de produire le résumé des tâches.")),
                () -> assertFalse(affichage.contains(
                        "========== RESUME DES TACHES =========="))
        );
    }

    private Tache creerTache(
            int id,
            Statut statut,
            LocalDate echeance)
            throws SaisieInvalideException {

        return new Tache(
                id,
                "Tâche de test " + id,
                Priorite.NORMALE,
                echeance,
                statut
        );
    }

    private String obtenirAffichage(
            List<Tache> taches,
            String cle) {

        TacheService service = new TacheService(creerRepository());
        service.remplacer(taches);

        Configuration configuration = creerConfiguration(cle);

        return obtenirAffichage(service, configuration);
    }

    private String obtenirAffichage(
            TacheService service,
            Configuration configuration) {

        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        PrintStream sortieOriginale = System.out;

        try (PrintStream capture = new PrintStream(
                sortie, true, StandardCharsets.UTF_8)) {

            System.setOut(capture);

            Console console = new Console();
            ResumeVue vue = new ResumeVue(console);

            ResumeControleur controleur =
                    new ResumeControleur(
                            service,
                            vue,
                            configuration
                    );

            controleur.executer();

        } finally {
            System.setOut(sortieOriginale);
        }

        return sortie.toString(StandardCharsets.UTF_8);
    }

    private TacheRepository creerRepository() {

        return new TacheRepository() {

            @Override
            public List<Tache> charger(Path sauvegarde) {
                return List.of();
            }

            @Override
            public void sauvegarder(List<Tache> liste) {
                // Aucun accès au disque nécessaire pour ces tests.
            }
        };
    }

    private Configuration creerConfiguration(String cle) {

        return Configuration.charger(
                Map.of(
                        "APP_ENV", "dev",
                        "RAPPORTS_CLE", cle
                ),
                new Properties()
        );
    }
}
