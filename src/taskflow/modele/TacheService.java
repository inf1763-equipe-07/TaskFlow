
package taskflow.modele;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TacheService {

    private final TacheRepository repository;
    private final List<Tache> taches = new ArrayList<>();

    private int prochainId = 1;

    public TacheService(TacheRepository repository) {
        this.repository = repository;
    }

    public List<Tache> lister() {
        return List.copyOf(taches);
    }

    public Optional<Tache> trouver(int id) {
        for (Tache tache : taches) {
            if (tache.id() == id) {
                return Optional.of(tache);
            }
        }
        return Optional.empty();
    }


/**
 * @param nouvelles liste des tâches qui remplacera la liste actuelle
 * @throws NullPointerException si la liste ou l'une de ses tâches est null
 */
    public void remplacer(List<Tache> nouvelles) {
        List<Tache> copie = List.copyOf(nouvelles);

        taches.clear();
        taches.addAll(copie);

        prochainId = taches.stream()
            .mapToInt(Tache::id)
            .max()
            .orElse(0) + 1;
    }

    private int prendreProchainId() {
        return prochainId++;
    }

    public void validerTitre(String titre) throws SaisieInvalideException {
        if (titre == null || titre.isBlank()) {
            throw new SaisieInvalideException("Le titre est obligatoire.");
        }
    }

    public Priorite interpreterPriorite(String saisie)
            throws SaisieInvalideException {
        if (saisie == null || saisie.isBlank()) {
            return Priorite.NORMALE;
        }

        return Priorite.depuisLibelle(saisie);
    }

    public LocalDate interpreterEcheance(String saisie)
            throws SaisieInvalideException {
        if (saisie == null || saisie.isBlank()) {
            return null;
        }

        if (!saisie.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new SaisieInvalideException(
                    "La date doit respecter le format AAAA-MM-JJ.");
        }

        try {
            return LocalDate.parse(saisie);
        } catch (DateTimeParseException e) {
            throw new SaisieInvalideException(
                    "La date indiquée n'existe pas dans le calendrier.");
        }
    }

    public Tache ajouter(String titre) throws SaisieInvalideException {
        return ajouter(titre, null, null);
    }

    public Tache ajouter(String titre, String prioriteSaisie)
            throws SaisieInvalideException {
        return ajouter(titre, prioriteSaisie, null);
    }

    public Tache ajouter(String titre, String prioriteSaisie,
                         LocalDate echeance)
            throws SaisieInvalideException {
        validerTitre(titre);
        Priorite priorite = interpreterPriorite(prioriteSaisie);

        Tache nouvelle = new Tache(
                prendreProchainId(),
                titre,
                priorite,
                echeance,
                Statut.A_FAIRE
        );

        taches.add(nouvelle);
        return nouvelle;
    }

    public void sauvegarder() throws java.io.IOException {
        repository.sauvegarder(lister());
    }

    public static List<Tache> charger(Path sauvegarde) throws IOException {
        List<String> lignes = Files.readAllLines(sauvegarde, StandardCharsets.UTF_8);
        List<Tache> resultat = new ArrayList<>();

        for (int i = 0; i < lignes.size(); i++) {
            String ligne = lignes.get(i).trim();
            if (ligne.isEmpty()) continue;

            String[] champs = ligne.split(";", 5);
            if (champs.length < 5) {
                System.err.println("Ligne " + (i + 1) + " ignorée");
                continue;
            }

            try {
                resultat.add(parserLigne(champs));
            } catch (Exception e) {
                System.err.println("Ligne " + (i + 1) + " ignorée (" + e.getMessage() + ")");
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

    public void chargerDepuis(Path sauvegarde) {
        try {
            remplacer(charger(sauvegarde));
        } catch (NoSuchFileException e) {
            System.out.println("Le fichier n'existe pas");
        } catch (IOException e) {
            System.out.println("Erreur de lecture : " + e.getMessage());
        }
    }


    public static Path creerDossier(Path dossier) throws IOException{
        return Files.createDirectories(dossier);
    }

    public void creerFichierVide(File sauvegarde){
        try{

            sauvegarde.createNewFile();

            System.out.println("Aucun fichier de sauvegarde trouve, un nouveau a ete cree");

        }catch(IOException IO){

            System.out.println("Une erreur s'est produite");

        }
    }

    public boolean estIllisible(File fichier){
        if(fichier.canRead()){
            return false;
        }
        else{return true;}
    }

}
