package taskflow.persistance;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import taskflow.modele.Tache;
import taskflow.modele.TacheRepository;

public class FichierTacheRepository implements TacheRepository {

    // L'emplacement du fichier de données
    private final Path chemin;

    public FichierTacheRepository(Path chemin) {
        this.chemin = chemin;
    }

    @Override
    public void sauvegarder(List<Tache> taches) throws IOException {
        String texte = serialiserTaches(taches);
        try {
            // Le chemin du dossier parent
            java.nio.file.Files.createDirectories(chemin.toAbsolutePath().getParent());

            // Crée le fichier ou remplace tout son contenu
            java.nio.file.Files.writeString(chemin, texte, java.nio.charset.StandardCharsets.UTF_8);

        } catch (java.nio.file.AccessDeniedException e) {

            throw new IOException("accès refusé à « " + e.getFile() + " »", e);

        } catch (java.nio.file.FileAlreadyExistsException e) {

            throw new IOException("« " + e.getFile() + " » est un fichier et non un dossier", e);

        } catch (IOException e) {

            throw new IOException("le fichier « " + chemin + " » n'a pas pu être écrit", e);
        }
    }

    private static String versLigne(Tache tache) {

        // Sans échéance, le champ reste vide
        String echeance = tache.echeance() == null ? "" : tache.echeance().toString();

        return String.join(";", String.valueOf(tache.id()), tache.priorite().name(), echeance,

                tache.statut().name(), tache.titre());
    }
   
    public List<Tache> charger(Path chemin) throws IOException {
        return List.of();
    }
    
    private static String serialiserTaches(List<Tache> taches) {
        StringBuilder texte = new StringBuilder();
        for (Tache tache : taches) {
            texte.append(versLigne(tache)).append('\n');
        }
        return texte.toString();
    }
}
