package taskflow.vue;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Scanner;


public class Console {

    private final Scanner clavier = new Scanner(System.in, StandardCharsets.UTF_8);
    private final PrintStream ecran = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    public String lire(String invite) {
        ecran.print(invite);
        ecran.flush(); // l'invite n'a pas de saut de ligne : on force son affichage avant la lecture
        if (!clavier.hasNextLine()) {
            throw new NoSuchElementException("fin de la saisie");
        }
        return clavier.nextLine();
    }

    public OptionalInt lireEntier(String invite) {
        String texte = lire(invite).trim();
        try {
            return OptionalInt.of(Integer.parseInt(texte));
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    public void afficher(String texte) {
        ecran.println(texte);
    }

    /** Écrit sur la sortie d'erreur (stderr), pour les erreurs qui arrêtent le démarrage. */
    public void afficherSurErreur(String texte) {
        System.err.println(texte);
    }

    public void afficherErreur(String message) {
        afficher("Erreur : " + message);
    }

    public void afficherSucces(String message) {
        afficher(message);
    }

    public void afficherTitre(String titre) {
        afficher("");
        afficher(titre.toUpperCase(Locale.ROOT));
        afficher("");
    }
}
