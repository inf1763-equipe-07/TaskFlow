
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
    void devraitCompterLesTachesParStatut() throws Exception {

        List<Tache> taches = List.of(
                creerTache(1, Statut.A_FAIRE, null),
                creerTache(2, Statut.A_FAIRE, null),
                creerTache(3, Statut.TERMINEE, null)
        );

        String affichage = obtenirAffichage(taches, "ABCD1234");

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
    void devraitCompterLesTachesEnRetard() throws Exception {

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

        String affichage = obtenirAffichage(taches, "ABCD1234");

        assertTrue(affichage.contains("Tâches en retard : 1"));
    }

    @Test
    void neDevraitPasCompterUneTacheTermineeEnRetard()
            throws Exception {

        List<Tache> taches = List.of(
                creerTache(
                        1, Statut.TERMINEE,
                        LocalDate.now().minusDays(5))
        );

        String affichage = obtenirAffichage(taches, "ABCD1234");

        assertTrue(affichage.contains("Tâches en retard : 0"));
    }

    @Test
    void devraitMasquerLaCleAcces() throws Exception {

        String affichage = obtenirAffichage(
                List.of(), "ABCD1234");

        assertAll(
                () -> assertTrue(affichage.contains(
                        "Clé d'accès : ABCD****")),
                () -> assertFalse(affichage.contains(
                        "ABCD1234"))
        );
    }

    @Test
    void devraitAfficherZeroPourUneListeVide() throws Exception {

        String affichage = obtenirAffichage(
                List.of(), "ABCD1234");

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

        TacheRepository repository = new TacheRepository() {

            @Override
            public List<Tache> charger(Path sauvegarde) {
                return List.of();
            }

            @Override
            public void sauvegarder(List<Tache> liste) {
                // Aucun accès au disque nécessaire pour ces tests.
            }
        };

        TacheService service = new TacheService(repository);
        service.remplacer(taches);

        Configuration configuration = Configuration.charger(
                Map.of(
                        "APP_ENV", "dev",
                        "RAPPORTS_CLE", cle
                ),
                new Properties()
        );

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
}
