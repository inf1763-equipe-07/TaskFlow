package taskflow.controleur;

import java.io.IOException;
import java.nio.file.Path;

import taskflow.modele.TacheService;
import taskflow.persistance.ExportExcel;
import taskflow.vue.ExportVue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExportControleur {

    private static final Logger logger =
            LoggerFactory.getLogger(ExportControleur.class);

    private final Path dossierExport;
    private final TacheService service;
    private final ExportVue vue;

    public ExportControleur(TacheService service,
                            ExportVue vue,
                            Path dossierExport) {
        this.service = service;
        this.vue = vue;
        this.dossierExport = dossierExport;
    }

    public void executer() {
        if (service.lister().isEmpty()) {
            vue.afficherAucuneTache();
            return;
        }

        if (!vue.demanderConfirmation()) {
            logger.info("Export Excel annulé.");
            return;
        }

        String nom = vue.demanderNom();

        try {
            Path fichier = ExportExcel.exporter(
                    service.lister(), dossierExport, nom);

            vue.afficherSucces(fichier);

            logger.info("Export Excel réussi : {} tâche(s) exportée(s).",
                    service.lister().size());

        } catch (IOException e) {
            vue.afficherErreur(dossierExport);
            logger.error("Échec de l'export Excel dans le dossier {}.",
                    dossierExport, e);
        }
    }
}