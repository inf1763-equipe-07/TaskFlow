package taskflow.configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Charge la configuration de TaskFlow selon l'environnement actif.
 * MP3 - Volet B (Issue #164).
 */
public final class Configuration {

    private final String environnement;
    private final Path donnees;
    private final Path exports;
    private final String rapportsUrl;
    private final String rapportsCle;

    private Configuration(String environnement, Path donnees,
                          Path exports, String rapportsUrl,
                          String rapportsCle) {

        this.environnement = environnement;
        this.donnees = donnees;
        this.exports = exports;
        this.rapportsUrl = rapportsUrl;
        this.rapportsCle = rapportsCle;
    }

    public static Configuration charger(
            Map<String, String> variables,
            Properties parametres) {

        // 1. Sélectionner et valider l'environnement
        String env = variables.getOrDefault("APP_ENV", "dev");

        if (!Set.of("dev", "test", "prod").contains(env)) {
            throw new IllegalArgumentException(
                    "APP_ENV invalide : utiliser dev, test ou prod.");
        }

        // 2. Charger la configuration de base et de l'environnement
        Properties fichiers = new Properties();

        chargerFichier("application.properties", fichiers);
        chargerFichier("application-" + env + ".properties", fichiers);

        // 3. Appliquer l'ordre de priorité
        String donnees = resoudre("taskflow.donnees",
                "TASKFLOW_DONNEES", variables, parametres, fichiers);

        String exports = resoudre("taskflow.exports",
                "TASKFLOW_EXPORTS", variables, parametres, fichiers);

        String url = resoudre("rapports.url",
                "RAPPORTS_URL", variables, parametres, fichiers);

        String cle = resoudre("rapports.cle",
                "RAPPORTS_CLE", variables, parametres, fichiers);

        // 4. Refuser un secret absent ou vide
        if (cle == null || cle.isBlank()) {
            throw new IllegalArgumentException(
                    "RAPPORTS_CLE obligatoire : définir la clé du service.");
        }

        return new Configuration(env, Path.of(donnees),
                Path.of(exports), url, cle);
    }

    private static void chargerFichier(String nom, Properties fichiers) {

        try (InputStream entree =
                     Configuration.class.getResourceAsStream("/" + nom)) {

            if (entree == null) {
                throw new IllegalStateException(
                        "Fichier de configuration introuvable : " + nom);
            }

            fichiers.load(entree);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible de lire le fichier : " + nom, e);
        }
    }

    private static String resoudre(
            String propriete,
            String variable,
            Map<String, String> variables,
            Properties parametres,
            Properties fichiers) {

        // Priorité 1 : paramètre JVM (-D)
        String valeur = parametres.getProperty(propriete);

        if (valeur != null) {
            return valeur;
        }

        // Priorité 2 : variable d'environnement
        valeur = variables.get(variable);

        if (valeur != null) {
            // Une URL facultative vide utilise celle du fichier.
            if (!variable.equals("RAPPORTS_URL") || !valeur.isBlank()) {
                return valeur;
            }
        }

        // Priorités 3 et 4 : environnement puis base
        return fichiers.getProperty(propriete);
    }

    public String environnement() {
        return environnement;
    }

    public Path donnees() {
        return donnees;
    }

    public Path exports() {
        return exports;
    }

    public String rapportsUrl() {
        return rapportsUrl;
    }

    public String rapportsCle() {
        return rapportsCle;
    }
}