package taskflow.persistance;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import taskflow.modele.Priorite;
import taskflow.modele.SaisieInvalideException;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.modele.TacheRepository;

public class FichierTacheRepository implements TacheRepository {

    // Sépare les champs d'une ligne du fichier : id;priorite;echeance;statut;titre
    private static final String SEPARATEUR = ";";

    // Nombre de champs d'une ligne. Le titre est le dernier : il peut contenir des « ; »
    private static final int NB_CHAMPS = 5;

    // L'emplacement du fichier de données
    private final Path chemin;

    // Les lignes ignorées lors du dernier chargement, avec leur raison
    private final List<String> lignesIgnorees = new ArrayList<>();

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

        return String.join(SEPARATEUR, String.valueOf(tache.id()), tache.priorite().name(), echeance,

                tache.statut().name(), tache.titre());
    }
   
    @Override
    public List<Tache> charger(Path sauvegarde) throws IOException {
        List<String> lignes = Files.readAllLines(sauvegarde, StandardCharsets.UTF_8);
        List<Tache> resultat = new ArrayList<>();
        lignesIgnorees.clear();

        for (int i = 0; i < lignes.size(); i++) {
            String ligne = lignes.get(i).trim();
            if (ligne.isEmpty()) continue;

            String[] champs = ligne.split(SEPARATEUR, NB_CHAMPS);
            if (champs.length < NB_CHAMPS) {
                lignesIgnorees.add("Ligne " + (i + 1) + " ignorée");
                continue;
            }

            try {
                resultat.add(parserLigne(champs));
            } catch (Exception e) {
                lignesIgnorees.add("Ligne " + (i + 1) + " ignorée (" + e.getMessage() + ")");
            }
        }

        return resultat;
    }

    /**
     * Convertit les champs d'une ligne du fichier en objet Tache.
     */
    private static Tache parserLigne(String[] champs)
            throws SaisieInvalideException {

        int id = Integer.parseInt(champs[0].trim());
        Priorite priorite = Priorite.valueOf(champs[1].trim().toUpperCase());

        LocalDate echeance = champs[2].trim().isEmpty()
                ? null
                : LocalDate.parse(champs[2].trim());

        Statut statut = Statut.valueOf(champs[3].trim().toUpperCase());
        String titre = champs[4].trim();

        return new Tache(id, titre, priorite, echeance, statut);
    }
    
    private static String serialiserTaches(List<Tache> taches) {
        StringBuilder texte = new StringBuilder();
        for (Tache tache : taches) {
            texte.append(versLigne(tache)).append('\n');
        }
        return texte.toString();
    }

    /** Les lignes ignorées lors du dernier chargement, avec leur raison (liste vide si aucune). */
    public List<String> lignesIgnorees() {
        return List.copyOf(lignesIgnorees);
    }

    public static Path creerDossier(Path dossier) throws IOException{
        return Files.createDirectories(dossier);
    }

    public void creerFichierVide(File sauvegarde) throws IOException {
        sauvegarde.createNewFile();
    }

    public boolean estIllisible(File fichier){
        if(fichier.canRead()){
            return false;
        }
        else{return true;}
    }
}
