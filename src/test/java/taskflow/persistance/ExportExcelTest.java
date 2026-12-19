// vérifie l'export des tâches dans un classeur Excel.
package taskflow.persistance;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

class ExportExcelTest {

    @TempDir
    Path dossier;

    private List<Tache> taches;

    @BeforeEach
    void preparer() throws Exception {
        taches = List.of(
                new Tache(1, "Préparer la démo", Priorite.ELEVEE,
                        LocalDate.of(2026, 12, 20), Statut.A_FAIRE),
                new Tache(2, "Relire le guide", Priorite.NORMALE,
                        null, Statut.TERMINEE));
    }

    @Test
    @DisplayName("Le classeur contient la feuille Tâches, l'en-tête puis une ligne par tâche")
    void classeurContientEnteteEtUneLigneParTache() throws Exception {

        // Arrange : préparer
        String nom = "rapport";

        // Act : agir
        Path classeur = ExportExcel.exporter(taches, dossier, nom);

        // Assert : vérifier
        try (Workbook lu = lire(classeur)) {
            Sheet feuille = lu.getSheet("Tâches");
            Row premiere = feuille.getRow(1);
            Cell echeance = premiere.getCell(3);
            assertAll(
                    () -> assertEquals(List.of("ID", "Titre", "Priorité", "Échéance", "Statut"),
                            textes(feuille.getRow(0))),
                    () -> assertEquals(2, feuille.getLastRowNum()),
                    () -> assertEquals(1.0, premiere.getCell(0).getNumericCellValue()),
                    () -> assertEquals("Préparer la démo", premiere.getCell(1).getStringCellValue()),
                    () -> assertEquals("Élevée", premiere.getCell(2).getStringCellValue()),
                    () -> assertTrue(DateUtil.isCellDateFormatted(echeance)),
                    () -> assertEquals(LocalDate.of(2026, 12, 20),
                            echeance.getLocalDateTimeCellValue().toLocalDate()),
                    () -> assertEquals("À faire", premiere.getCell(4).getStringCellValue()));
        }
    }

    @Test
    @DisplayName("Une tâche sans échéance laisse la cellule Échéance vide")
    void tacheSansEcheanceLaisseLaCelluleVide() throws Exception {

        // Arrange : préparer
        String nom = "rapport";

        // Act : agir
        Path classeur = ExportExcel.exporter(taches, dossier, nom);

        // Assert : vérifier
        try (Workbook lu = lire(classeur)) {
            Row sansEcheance = lu.getSheet("Tâches").getRow(2);
            assertAll(
                    () -> assertNull(sansEcheance.getCell(3)),
                    () -> assertEquals("Terminée", sansEcheance.getCell(4).getStringCellValue()));
        }
    }

    @ParameterizedTest(name = "« {0} » devient {1}")
    @CsvSource(delimiterString = "=>", textBlock = """
            rapport                 => rapport.xlsx
            rapport.xlsx            => rapport.xlsx
            Rapport.XLSX            => Rapport.xlsx
            '  bilan de décembre  ' => bilan de décembre.xlsx
            'mes:taches?<2026>|"*'  => mestaches2026.xlsx
            dossier/sous\\nom       => dossiersousnom.xlsx
            """)
    @DisplayName("Le nom saisi est nettoyé et reçoit une seule extension .xlsx")
    void nomSaisiNettoyeAvecExtension(String nomSaisi, String nomAttendu) throws Exception {

        // Arrange : préparer
        Path attendu = dossier.resolve(nomAttendu);

        // Act : agir
        Path classeur = ExportExcel.exporter(taches, dossier, nomSaisi);

        // Assert : vérifier
        assertAll(
                () -> assertEquals(attendu, classeur),
                () -> assertTrue(Files.isRegularFile(classeur)));
    }

    @ParameterizedTest(name = "nom saisi : [{0}]")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", ":*?", ".xlsx"})
    @DisplayName("Sans nom utilisable, le classeur reçoit le nom automatique taches_AAAA-MM-JJ_HH-mm-ss.xlsx")
    void nomAutomatiqueSansNomUtilisable(String nomSaisi) throws Exception {

        // Arrange : préparer
        String format = "taches_\\d{4}-\\d{2}-\\d{2}_\\d{2}-\\d{2}-\\d{2}\\.xlsx";

        // Act : agir
        Path classeur = ExportExcel.exporter(taches, dossier, nomSaisi);

        // Assert : vérifier
        assertTrue(classeur.getFileName().toString().matches(format),
                () -> "nom obtenu : " + classeur.getFileName());
    }

    @Test
    @DisplayName("Le dossier d'export est créé s'il n'existe pas encore")
    void dossierExportCreeSIlNExistePas() throws Exception {

        // Arrange : préparer
        Path export = dossier.resolve("export");

        // Act : agir
        Path classeur = ExportExcel.exporter(taches, export, "rapport");

        // Assert : vérifier
        assertAll(
                () -> assertEquals(export.resolve("rapport.xlsx"), classeur),
                () -> assertTrue(Files.isRegularFile(classeur)));
    }

    @Test
    @DisplayName("Exporter vers un dossier qui est en réalité un fichier lève une exception")
    void exporterVersUnFichierAuLieuDUnDossierEchoue() throws Exception {

        // Arrange : préparer
        Path fichierBloquant = Files.createFile(dossier.resolve("export"));

        // Act : agir
        Executable exporter = () -> ExportExcel.exporter(taches, fichierBloquant, "rapport");

        // Assert : vérifier
        assertThrows(IOException.class, exporter);
    }

    @Test
    @DisplayName("Un nouvel export sous le même nom remplace le classeur précédent")
    void nouvelExportSousLeMemeNomRemplaceLeClasseur() throws Exception {

        // Arrange : préparer
        ExportExcel.exporter(taches, dossier, "rapport");

        // Act : agir
        Path classeur = ExportExcel.exporter(List.of(taches.get(0)), dossier, "rapport");

        // Assert : vérifier
        try (Workbook lu = lire(classeur)) {
            assertEquals(1, lu.getSheet("Tâches").getLastRowNum());
        }
    }

    private static Workbook lire(Path classeur) throws IOException {
        try (InputStream entree = Files.newInputStream(classeur)) {
            return new XSSFWorkbook(entree);
        }
    }

    private static List<String> textes(Row ligne) {
        List<String> textes = new ArrayList<>();
        ligne.forEach(cellule -> textes.add(cellule.getStringCellValue()));
        return textes;
    }
}
