
package taskflow.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TacheTest {

    @Test
    @DisplayName("Une tâche terminée possède le statut TERMINEE")
    void terminerTacheChangeSonStatut() throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "Préparer une facture",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        tache.terminer();

        assertEquals(Statut.TERMINEE, tache.statut());
    }

    @Test
    @DisplayName("Refuser un identifiant égal à zéro")
    void refuserIdentifiantZero() {
        assertThrows(
                SaisieInvalideException.class,
                () -> new Tache(0, "Tester", Priorite.NORMALE,
                        null, Statut.A_FAIRE)
        );
    }

    @Test
    @DisplayName("Refuser un identifiant négatif")
    void refuserIdentifiantNegatif() {
        assertThrows(
                SaisieInvalideException.class,
                () -> new Tache(-1, "Tester", Priorite.NORMALE,
                        null, Statut.A_FAIRE)
        );
    }

    @Test
    @DisplayName("Refuser un titre vide")
    void refuserTitreVide() {
        assertThrows(
                SaisieInvalideException.class,
                () -> new Tache(1, " ", Priorite.NORMALE,
                        null, Statut.A_FAIRE)
        );
    }

    @Test
    @DisplayName("Supprimer les espaces autour du titre")
    void supprimerEspacesDuTitre() throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "  Préparer le rapport  ",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        assertEquals("Préparer le rapport", tache.titre());
    }

    @Test
    @DisplayName("Refuser une priorité nulle")
    void refuserPrioriteNulle() {
        assertThrows(
                NullPointerException.class,
                () -> new Tache(1, "Tester", null,
                        null, Statut.A_FAIRE)
        );
    }

    @Test
    @DisplayName("Refuser un statut nul")
    void refuserStatutNul() {
        assertThrows(
                NullPointerException.class,
                () -> new Tache(1, "Tester", Priorite.NORMALE,
                        null, null)
        );
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche")
    void modifierPriorite() throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "Tester",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        tache.changerPriorite(Priorite.ELEVEE);

        assertEquals(Priorite.ELEVEE, tache.priorite());
    }

    @Test
    @DisplayName("Refuser une nouvelle priorité nulle")
    void refuserNouvellePrioriteNulle()
            throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "Tester",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        assertThrows(
                NullPointerException.class,
                () -> tache.changerPriorite(null)
        );
    }

    @Test
    @DisplayName("Définir une échéance valide")
    void definirEcheanceValide() throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "Tester",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        LocalDate date = LocalDate.of(2026, 12, 25);

        tache.definirEcheance("2026-12-25");

        assertEquals(date, tache.echeance());
    }

    @Test
    @DisplayName("Refuser une échéance vide")
    void refuserEcheanceVide() throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "Tester",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        assertThrows(
                SaisieInvalideException.class,
                () -> tache.definirEcheance(" ")
        );
    }

    @Test
    @DisplayName("Refuser une date inexistante")
    void refuserDateInexistante() throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "Tester",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        assertThrows(
                SaisieInvalideException.class,
                () -> tache.definirEcheance("2026-02-30")
        );
    }

    @Test
    @DisplayName("Retirer une échéance existante")
    void retirerEcheance() throws SaisieInvalideException {

        Tache tache = new Tache(
                1,
                "Tester",
                Priorite.NORMALE,
                LocalDate.of(2026, 12, 25),
                Statut.A_FAIRE
        );

        tache.retirerEcheance();

        assertNull(tache.echeance());
    }

    @ParameterizedTest
    @CsvSource({
            "2026-12-18, true",
            "2026-12-19, false",
            "2026-12-20, false"
    })
    @DisplayName("Vérifier les tâches en retard selon leur échéance")
    void verifierSiTacheEstEnRetard(
            String dateEcheance,
            boolean resultatAttendu
    ) throws SaisieInvalideException {

        // Arrange
        Tache tache = new Tache(
                1,
                "Préparer une facture",
                Priorite.NORMALE,
                LocalDate.parse(dateEcheance),
                Statut.A_FAIRE
        );

        // Act
        boolean resultat = tache.estEnRetard(
                LocalDate.of(2026, 12, 19)
        );

        // Assert
        assertEquals(resultatAttendu, resultat);
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est pas en retard")
    void tacheSansEcheanceNestPasEnRetard()
            throws SaisieInvalideException {

        // Arrange
        Tache tache = new Tache(
                1,
                "Préparer une facture",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        // Act
        boolean resultat = tache.estEnRetard(
                LocalDate.of(2026, 12, 19)
        );

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche terminée n'est pas en retard")
    void tacheTermineeNestPasEnRetard()
            throws SaisieInvalideException {

        // Arrange
        Tache tache = new Tache(
                1,
                "Préparer une facture",
                Priorite.NORMALE,
                LocalDate.of(2026, 12, 18),
                Statut.TERMINEE
        );

        // Act
        boolean resultat = tache.estEnRetard(
                LocalDate.of(2026, 12, 19)
        );

        // Assert
        assertFalse(resultat);
    }

    @ParameterizedTest
    @CsvSource({
            "0, false",
            "1, true",
            "2, true"
    })
    @DisplayName("Accepter un identifiant seulement à partir de 1")
    void validerIdentifiantAutourDeLaLimite(
            int identifiant,
            boolean accepte
    ) {

        // Arrange
        // Act
        if (accepte) {
            // Assert
            assertDoesNotThrow(() -> new Tache(
                    identifiant,
                    "Tester",
                    Priorite.NORMALE,
                    null,
                    Statut.A_FAIRE
            ));
        } else {
            // Assert
            assertThrows(
                    SaisieInvalideException.class,
                    () -> new Tache(
                            identifiant,
                            "Tester",
                            Priorite.NORMALE,
                            null,
                            Statut.A_FAIRE
                    )
            );
        }
    }
}
