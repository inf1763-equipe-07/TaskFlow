package taskflow.modele;

import java.io.IOException;
import java.util.List;
import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;


public interface TacheRepository {

    List<Tache> charger(Path sauvegarde) throws IOException;

    void sauvegarder(List<Tache> taches) throws IOException;
}
