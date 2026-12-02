package taskflow.persistance;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import taskflow.modele.Tache;

public class ExportExcel {

    private static final String[] TITRES = {"ID", "Titre", "Priorité", "Échéance", "Statut"};

    public static Path exporter(List<Tache> taches, Path dossier, String nom) throws IOException {
        Files.createDirectories(dossier);
        Path destination = dossier.resolve(nettoyer(nom) + ".xlsx");

        try (Workbook classeur = new XSSFWorkbook();
             OutputStream sortie = Files.newOutputStream(destination)) {

            Sheet feuille = classeur.createSheet("Tâches");

            // Style gras pour l'en-tête
            Font gras = classeur.createFont();
            gras.setBold(true);
            CellStyle styleEntete = classeur.createCellStyle();
            styleEntete.setFont(gras);

            // Style de date pour la colonne échéance
            CellStyle styleDate = classeur.createCellStyle();
            styleDate.setDataFormat(
                classeur.getCreationHelper().createDataFormat().getFormat("yyyy-mm-dd"));

            // En-tête
            Row entete = feuille.createRow(0);
            for (int i = 0; i < TITRES.length; i++) {
                Cell c = entete.createCell(i);
                c.setCellValue(TITRES[i]);
                c.setCellStyle(styleEntete);
            }

            // Données
            int ligne = 1;
            for (Tache t : taches) {
                Row row = feuille.createRow(ligne++);
                row.createCell(0).setCellValue(t.id());
                row.createCell(1).setCellValue(t.titre());
                row.createCell(2).setCellValue(t.priorite().name());
                if (t.echeance() != null) {
                    Cell c = row.createCell(3);
                    c.setCellValue(t.echeance());
                    c.setCellStyle(styleDate);
                }
                row.createCell(4).setCellValue(t.statut().name());
            }

            for (int i = 0; i < TITRES.length; i++) {
                feuille.autoSizeColumn(i);
            }

            classeur.write(sortie);
        }
        return destination;
    }

    private static String nomParDefaut() {
        return "taches_" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
    }

    private static String nettoyer(String nom) {
        String s = nom == null ? "" : nom.strip();
        if (s.toLowerCase().endsWith(".xlsx")) {
            s = s.substring(0, s.length() - 5);
        }
        s = s.replaceAll("[\\\\/:*?\"<>|]", "");
        return s.isBlank() ? nomParDefaut() : s;
    }
}