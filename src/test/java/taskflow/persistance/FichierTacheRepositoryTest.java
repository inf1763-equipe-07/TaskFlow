// vérifie la sauvegarde et le rechargement des tâches dans le fichier de données.
package taskflow.persistance;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import taskflow.modele.Priorite;
import taskflow.modele.SaisieInvalideException;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

class FichierTacheRepositoryTest {

    @TempDir
    Path dossier;

    private Path fichier;
    private FichierTacheRepository repository;

    @BeforeEach
    void preparer() {
        fichier = dossier.resolve("Sauvegarde.txt");
        repository = new FichierTacheRepository(fichier);
    }

    @Test
    @DisplayName("Des tâches sauvegardées puis rechargées gardent tous leurs champs")
    void sauvegarderPuisChargerConserveLesTaches() throws Exception {

        // Arrange : préparer
        List<Tache> taches = List.of(
                new Tache(1, "Préparer la réunion d'équipe", Priorite.ELEVEE,
                        LocalDate.of(2026, 12, 15), Statut.A_FAIRE),
                new Tache(2, "Réviser le budget; version finale", Priorite.NORMALE,
                        null, Statut.A_FAIRE),
                new Tache(7, "Archiver les dossiers", Priorite.BASSE,
                        LocalDate.of(2026, 11, 30), Statut.TERMINEE));

        // Act : agir
        repository.sauvegarder(taches);
        List<Tache> rechargees = repository.charger(fichier);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(champs(taches), champs(rechargees)),
                () -> assertTrue(repository.lignesIgnorees().isEmpty()));
    }

    @Test
    @DisplayName("Un fichier de la version 1.0.0 est rechargé puis réécrit à l'identique")
    void fichierVersion100RechargePuisReecritALIdentique() throws Exception {

        // Arrange : préparer
        String contenuVersion100 = """
                1;ELEVEE;2026-12-15;A_FAIRE;Préparer la réunion d'équipe
                2;NORMALE;;A_FAIRE;Réviser le budget; version finale
                3;BASSE;2026-11-30;TERMINEE;Archiver les anciens dossiers
                4;NORMALE;;TERMINEE;Écrire le compte rendu
                """;
        Files.writeString(fichier, contenuVersion100, StandardCharsets.UTF_8);

        // Act : agir
        List<Tache> taches = repository.charger(fichier);
        repository.sauvegarder(taches);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(4, taches.size()),
                () -> assertEquals(contenuVersion100,
                        Files.readString(fichier, StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("Une nouvelle sauvegarde remplace tout le contenu précédent du fichier")
    void sauvegarderRemplaceLeContenuPrecedent() throws Exception {

        // Arrange : préparer
        repository.sauvegarder(List.of(
                tache(1, "Ancienne tâche"),
                tache(2, "Autre ancienne tâche")));

        // Act : agir
        repository.sauvegarder(List.of(tache(3, "Nouvelle tâche")));

        // Assert : vérifier
        assertEquals("3;NORMALE;;A_FAIRE;Nouvelle tâche\n",
                Files.readString(fichier, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("La sauvegarde crée les dossiers manquants du chemin")
    void sauvegarderCreeLesDossiersManquants() throws Exception {

        // Arrange : préparer
        Path profond = dossier.resolve("donnees").resolve("2026").resolve("Sauvegarde.txt");
        FichierTacheRepository repositoryProfond = new FichierTacheRepository(profond);

        // Act : agir
        repositoryProfond.sauvegarder(List.of(tache(1, "Tâche rangée")));

        // Assert : vérifier
        assertEquals("1;NORMALE;;A_FAIRE;Tâche rangée\n",
                Files.readString(profond, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Une liste vide donne un fichier vide, rechargé sans aucune tâche")
    void listeVideDonneUnFichierVide() throws Exception {

        // Arrange : préparer
        List<Tache> aucuneTache = List.of();

        // Act : agir
        repository.sauvegarder(aucuneTache);
        List<Tache> rechargees = repository.charger(fichier);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(0, Files.size(fichier)),
                () -> assertTrue(rechargees.isEmpty()));
    }

    @ParameterizedTest(name = "« {0} » : {1} tâche(s) chargée(s)")
    @CsvSource(delimiter = '|', textBlock = """
            1;NORMALE;;A_FAIRE             | 0 |
            1;NORMALE;;A_FAIRE;Titre       | 1 | Titre
            1;NORMALE;;A_FAIRE;Titre;Suite | 1 | Titre;Suite
            """)
    @DisplayName("Une ligne est chargée à partir de cinq champs, le surplus restant dans le titre")
    void ligneChargeeAPartirDeCinqChamps(String ligne, int tachesAttendues, String titreAttendu)
            throws Exception {

        // Arrange : préparer
        Files.writeString(fichier, ligne + "\n", StandardCharsets.UTF_8);

        // Act : agir
        List<Tache> taches = repository.charger(fichier);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(tachesAttendues, taches.size()),
                () -> assertEquals(titreAttendu, taches.isEmpty() ? null : taches.get(0).titre()));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            priorité inconnue         | 2;URGENTE;;A_FAIRE;Tâche abîmée
            statut inconnu            | 2;NORMALE;;EN_COURS;Tâche abîmée
            date impossible           | 2;BASSE;2026-02-30;A_FAIRE;Tâche abîmée
            identifiant non numérique | abc;NORMALE;;A_FAIRE;Tâche abîmée
            identifiant nul           | 0;NORMALE;;A_FAIRE;Tâche abîmée
            titre vide                | 2;NORMALE;;A_FAIRE;
            """)
    @DisplayName("Une ligne mal formée est ignorée et signalée, les autres tâches sont chargées")
    void ligneMalFormeeIgnoreeEtSignalee(String cas, String ligneAbimee) throws Exception {

        // Arrange : préparer
        Files.writeString(fichier,
                "1;NORMALE;;A_FAIRE;Première\n"
                        + ligneAbimee + "\n"
                        + "3;NORMALE;;A_FAIRE;Troisième\n",
                StandardCharsets.UTF_8);

        // Act : agir
        List<Tache> taches = repository.charger(fichier);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(List.of(1, 3), taches.stream().map(Tache::id).toList()),
                () -> assertEquals(1, repository.lignesIgnorees().size()),
                () -> assertTrue(repository.lignesIgnorees().get(0).startsWith("Ligne 2 ignorée")));
    }

    @Test
    @DisplayName("Une ligne dont l'identifiant est déjà chargé est ignorée et signalée")
    void ligneAvecIdentifiantEnDoubleIgnoreeEtSignalee() throws Exception {

        // Arrange : préparer
        Files.writeString(fichier,
                "1;NORMALE;;A_FAIRE;Première\n"
                        + "1;ELEVEE;;A_FAIRE;Doublon de la première\n"
                        + "2;NORMALE;;A_FAIRE;Deuxième\n",
                StandardCharsets.UTF_8);

        // Act : agir
        List<Tache> taches = repository.charger(fichier);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(List.of(1, 2), taches.stream().map(Tache::id).toList()),
                () -> assertEquals(List.of("Ligne 2 ignorée (identifiant 1 en double)"),
                        repository.lignesIgnorees()));
    }

    @Test
    @DisplayName("Les lignes vides sont sautées sans être signalées comme ignorées")
    void lignesVidesSauteesSansSignalement() throws Exception {

        // Arrange : préparer
        Files.writeString(fichier,
                "\n1;NORMALE;;A_FAIRE;Première\n   \n2;BASSE;;A_FAIRE;Deuxième\n\n",
                StandardCharsets.UTF_8);

        // Act : agir
        List<Tache> taches = repository.charger(fichier);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(List.of(1, 2), taches.stream().map(Tache::id).toList()),
                () -> assertTrue(repository.lignesIgnorees().isEmpty()));
    }

    @Test
    @DisplayName("Les lignes ignorées d'un chargement précédent ne sont plus signalées au suivant")
    void lignesIgnoreesOublieesAuChargementSuivant() throws Exception {

        // Arrange : préparer
        Files.writeString(fichier, "1;URGENTE;;A_FAIRE;Tâche abîmée\n", StandardCharsets.UTF_8);
        repository.charger(fichier);
        Files.writeString(fichier, "1;NORMALE;;A_FAIRE;Tâche correcte\n", StandardCharsets.UTF_8);

        // Act : agir
        repository.charger(fichier);

        // Assert : vérifier
        assertTrue(repository.lignesIgnorees().isEmpty());
    }

    @Test
    @DisplayName("Charger un fichier absent lève une exception")
    void chargerFichierAbsentLeveUneException() {

        // Arrange : préparer
        Path absent = dossier.resolve("absent.txt");

        // Act : agir
        Executable charger = () -> repository.charger(absent);

        // Assert : vérifier
        assertThrows(NoSuchFileException.class, charger);
    }

    @Test
    @DisplayName("Charger un fichier qui n'est pas en UTF-8 lève une exception")
    void chargerFichierNonUtf8LeveUneException() throws Exception {

        // Arrange : préparer
        Files.write(fichier,
                "1;NORMALE;;A_FAIRE;Tâche en Latin-1\n".getBytes(StandardCharsets.ISO_8859_1));

        // Act : agir
        Executable charger = () -> repository.charger(fichier);

        // Assert : vérifier
        assertThrows(CharacterCodingException.class, charger);
    }

    @Test
    @DisplayName("Sauvegarder quand un fichier occupe la place du dossier échoue avec un message clair")
    void sauvegarderDossierOccupeParUnFichierEchoue() throws Exception {

        // Arrange : préparer
        Path fichierBloquant = Files.createFile(dossier.resolve("donnees"));
        FichierTacheRepository repositoryBloque =
                new FichierTacheRepository(fichierBloquant.resolve("Sauvegarde.txt"));

        // Act : agir
        Executable sauvegarder = () -> repositoryBloque.sauvegarder(List.of(tache(1, "Tâche")));

        // Assert : vérifier
        IOException erreur = assertThrows(IOException.class, sauvegarder);
        assertTrue(erreur.getMessage().endsWith("est un fichier et non un dossier"));
    }

    @Test
    @DisplayName("Sauvegarder vers un chemin qui désigne un dossier échoue sans toucher au dossier")
    void sauvegarderVersUnDossierEchoue() throws Exception {

        // Arrange : préparer
        Path dossierExistant = Files.createDirectory(dossier.resolve("donnees"));
        FichierTacheRepository repositoryDossier = new FichierTacheRepository(dossierExistant);

        // Act : agir
        Executable sauvegarder = () -> repositoryDossier.sauvegarder(List.of(tache(1, "Tâche")));

        // Assert : vérifier
        assertAll(
                () -> assertThrows(IOException.class, sauvegarder),
                () -> assertTrue(Files.isDirectory(dossierExistant)));
    }

    @Test
    @DisplayName("La création du dossier de sauvegarde crée les dossiers manquants")
    void creerDossierCreeLesDossiersManquants() throws Exception {

        // Arrange : préparer
        Path manquant = dossier.resolve("nouveau-dossier").resolve("donnees");

        // Act : agir
        Path cree = FichierTacheRepository.creerDossier(manquant);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(manquant, cree),
                () -> assertTrue(Files.isDirectory(manquant)));
    }

    @Test
    @DisplayName("Le fichier de données absent est créé vide")
    void creerFichierVideCreeUnFichierAbsent() throws Exception {

        // Arrange : préparer
        Path absent = dossier.resolve("nouveau.txt");

        // Act : agir
        repository.creerFichierVide(absent.toFile());

        // Assert : vérifier
        assertAll(
                () -> assertTrue(Files.isRegularFile(absent)),
                () -> assertEquals(0, Files.size(absent)));
    }

    @Test
    @DisplayName("Créer le fichier vide ne remplace jamais un fichier de données existant")
    void creerFichierVideNeRemplacePasUnFichierExistant() throws Exception {

        // Arrange : préparer
        Files.writeString(fichier, "1;NORMALE;;A_FAIRE;À conserver\n", StandardCharsets.UTF_8);

        // Act : agir
        repository.creerFichierVide(fichier.toFile());

        // Assert : vérifier
        assertEquals("1;NORMALE;;A_FAIRE;À conserver\n",
                Files.readString(fichier, StandardCharsets.UTF_8));
    }

    private static Tache tache(int id, String titre) throws SaisieInvalideException {
        return new Tache(id, titre, Priorite.NORMALE, null, Statut.A_FAIRE);
    }

    private static List<List<Object>> champs(List<Tache> taches) {
        return taches.stream()
                .map(t -> Arrays.<Object>asList(
                        t.id(), t.titre(), t.priorite(), t.echeance(), t.statut()))
                .toList();
    }
}
