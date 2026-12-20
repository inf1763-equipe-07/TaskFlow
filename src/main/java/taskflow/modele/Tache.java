package taskflow.modele;

import java.time.LocalDate;
import java.util.Objects;

public class Tache {

    // L'identifiant et le titre ne changent jamais après la création.
    private final int id;
    private final String titre;
    private Priorite priorite;
    private LocalDate echeance;
    private Statut statut;

    public Tache(int id, String titre, Priorite priorite, LocalDate echeance, Statut statut)
            throws SaisieInvalideException {
        if (id <= 0) {
            throw new SaisieInvalideException("l'identifiant doit être un entier positif.");
        }
        if (titre == null || titre.isBlank()) {
            throw new SaisieInvalideException("le titre est obligatoire.");
        }
        this.id = id;
        this.titre = titre.trim();
        this.priorite = Objects.requireNonNull(priorite, "priorite");
        this.echeance = echeance;
        this.statut = Objects.requireNonNull(statut, "statut");
    }

    public int id() {
        return id;
    }

    public String titre() {
        return titre;
    }

    public Priorite priorite() {
        return priorite;
    }

    public LocalDate echeance() { //null signifie aucune echeance
        return echeance;
    }

    public Statut statut() {
        return statut;
    }

    public void terminer() {
        this.statut = Statut.TERMINEE;
    }

    public void changerPriorite(Priorite nouvelle) {
        this.priorite = Objects.requireNonNull(nouvelle, "priorite");
    }


    /**
     * Définit ou modifie l'échéance à partir du texte saisi.
     *
     * @param texteDate date au format AAAA-MM-JJ
     * @throws SaisieInvalideException si le texte ne représente pas une date valide
     */
    public void definirEcheance(String texteDate)
            throws SaisieInvalideException {

        if (texteDate == null || texteDate.isBlank()) {
            throw new SaisieInvalideException(
                    "l'échéance doit être une date valide au format AAAA-MM-JJ.");
        }

        try {
            LocalDate nouvelleEcheance = LocalDate.parse(texteDate);
            this.echeance = nouvelleEcheance;
        } catch (java.time.format.DateTimeParseException e) {
            throw new SaisieInvalideException(
                    "date invalide. Utilisez le format AAAA-MM-JJ.");
        }
    }

    public void retirerEcheance() {
        this.echeance = null;
    }

/**
 * Vérifie si la tâche est en retard.
 *
 * Une tâche est en retard si elle possède une échéance
 * antérieure à la date de référence et qu'elle n'est pas terminée.
 *
 * @param aujourdHui date utilisée pour vérifier le retard
 * @return true si la tâche est en retard, false sinon
 */
public boolean estEnRetard(LocalDate aujourdHui) {
    return echeance != null
            && echeance.isBefore(aujourdHui)
            && statut != Statut.TERMINEE;
}

    
}
