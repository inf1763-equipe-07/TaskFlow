package taskflow.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TacheTest {

    @Test
    @DisplayName("Une tâche terminée possède le statut TERMINEE")
    void terminerTacheChangeSonStatut() throws SaisieInvalideException {

        // Arrange : préparer
        Tache tache = new Tache(
                1,
                "Préparer une facture",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        // Act : agir
        tache.terminer();

        // Assert : vérifier
        assertEquals(Statut.TERMINEE, tache.statut());
    }
}
