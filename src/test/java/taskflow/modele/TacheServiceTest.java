
package taskflow.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TacheServiceTest {

    private TacheService service;

    @BeforeEach
    void setUp() {
        service = new TacheService(new TacheRepository() {
            @Override
            public List<Tache> charger(Path sauvegarde) {
                return List.of();
            }

            @Override
            public void sauvegarder(List<Tache> taches) {
                // Dépôt simulé pour les tests.
            }
        });
    }

    @Test
    @DisplayName("Ajouter une tâche avec les valeurs par défaut")
    void ajouterTacheParDefaut() throws SaisieInvalideException {
        Tache tache = service.ajouter("Préparer une facture");

        assertAll(
                () -> assertEquals(1, tache.id()),
                () -> assertEquals("Préparer une facture", tache.titre()),
                () -> assertEquals(Priorite.NORMALE, tache.priorite()),
                () -> assertEquals(Statut.A_FAIRE, tache.statut()),
                () -> assertNull(tache.echeance())
        );
    }

    @Test
    @DisplayName("Ajouter une tâche avec une priorité")
    void ajouterTacheAvecPriorite() throws SaisieInvalideException {
        Tache tache = service.ajouter("Faire les tests", "Élevée");

        assertEquals(Priorite.ELEVEE, tache.priorite());
    }

    @Test
    @DisplayName("Ajouter une tâche avec une échéance")
    void ajouterTacheAvecEcheance() throws SaisieInvalideException {
        LocalDate date = LocalDate.of(2026, 12, 25);

        Tache tache = service.ajouter(
                "Préparer le rapport",
                "Normale",
                date
        );

        assertEquals(date, tache.echeance());
    }

    @Test
    @DisplayName("Refuser un titre vide")
    void refuserTitreVide() {
        assertThrows(
                SaisieInvalideException.class,
                () -> service.ajouter(" ")
        );
    }

    @Test
    @DisplayName("Refuser une priorité invalide")
    void refuserPrioriteInvalide() {
        assertThrows(
                SaisieInvalideException.class,
                () -> service.ajouter("Tester", "Urgente")
        );
    }

    @Test
    @DisplayName("Interpréter une priorité vide comme normale")
    void prioriteVideEstNormale() throws SaisieInvalideException {
        assertEquals(
                Priorite.NORMALE,
                service.interpreterPriorite(" ")
        );
    }

    @Test
    @DisplayName("Interpréter une échéance valide")
    void interpreterEcheanceValide() throws SaisieInvalideException {
        assertEquals(
                LocalDate.of(2026, 12, 25),
                service.interpreterEcheance("2026-12-25")
        );
    }

    @Test
    @DisplayName("Une échéance vide signifie aucune échéance")
    void interpreterEcheanceVide() throws SaisieInvalideException {
        assertNull(service.interpreterEcheance(" "));
    }

    @Test
    @DisplayName("Refuser un format de date invalide")
    void refuserFormatDateInvalide() {
        assertThrows(
                SaisieInvalideException.class,
                () -> service.interpreterEcheance("25-12-2026")
        );
    }

    @Test
    @DisplayName("Refuser une date inexistante")
    void refuserDateInexistante() {
        assertThrows(
                SaisieInvalideException.class,
                () -> service.interpreterEcheance("2026-02-30")
        );
    }

    @Test
    @DisplayName("Trouver une tâche existante")
    void trouverTacheExistante() throws SaisieInvalideException {
        Tache tache = service.ajouter("Tester");

        assertTrue(service.trouver(tache.id()).isPresent());
    }

    @Test
    @DisplayName("Ne pas trouver une tâche inexistante")
    void trouverTacheInexistante() {
        assertTrue(service.trouver(999).isEmpty());
    }

    @Test
    @DisplayName("Lister toutes les tâches")
    void listerTaches() throws SaisieInvalideException {
        service.ajouter("Tâche 1");
        service.ajouter("Tâche 2");

        assertEquals(2, service.lister().size());
    }

    @Test
    @DisplayName("Remplacer la liste des tâches")
    void remplacerTaches() throws SaisieInvalideException {
        Tache tache = new Tache(
                5,
                "Nouvelle tâche",
                Priorite.BASSE,
                null,
                Statut.A_FAIRE
        );

        service.remplacer(List.of(tache));

        assertAll(
                () -> assertEquals(1, service.lister().size()),
                () -> assertEquals(5, service.lister().get(0).id())
        );
    }

    @Test
    @DisplayName("Recalculer le prochain identifiant après remplacement")
    void recalculerProchainIdentifiant() throws SaisieInvalideException {
        Tache tache = new Tache(
                10,
                "Tâche existante",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        service.remplacer(List.of(tache));

        Tache suivante = service.ajouter("Nouvelle tâche");

        assertEquals(11, suivante.id());
    }

    @ParameterizedTest
    @CsvSource({
            "Normale, NORMALE",
            "Élevée, ELEVEE",
            "Basse, BASSE"
    })
    @DisplayName("Interpréter les différentes priorités")
    void interpreterPriorites(String saisie, Priorite attendue)
            throws SaisieInvalideException {

        assertEquals(
                attendue,
                service.interpreterPriorite(saisie)
        );
    }
}
