package taskflow.controleur;

import java.io.IOException;
import java.nio.file.Path;

import taskflow.modele.TacheService;
import taskflow.persistance.ExportExcel;
import taskflow.vue.ExportVue;

public class ExportControleur {

    private static final Path DOSSIER_EXPORT = Path.of("export");

    private final TacheService service;
    private final ExportVue vue;

    public ExportControleur(TacheService service, ExportVue vue) {
        this.service = service;
        this.vue = vue;
    }

    public void executer() {
        if (service.lister().isEmpty()) {
            vue.afficherAucuneTache();
            return;
        }
        if (!vue.demanderConfirmation()) {
            return;
        }
        String nom = vue.demanderNom();
        try {
            Path fichier = ExportExcel.exporter(service.lister(), DOSSIER_EXPORT, nom);
            vue.afficherSucces(fichier);
        } catch (IOException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}