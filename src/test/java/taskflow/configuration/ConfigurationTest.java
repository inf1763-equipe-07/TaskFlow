package taskflow.configuration;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {

    private Map<String, String> variables;
    private Properties parametres;

    @BeforeEach
    void preparer() {
        variables = new HashMap<>();
        parametres = new Properties();

        // Génération d'une clé fictive pour les tests
        variables.put("RAPPORTS_CLE", UUID.randomUUID().toString());
    }

    @Test
    @DisplayName("L'environnement par défaut est dev")
    void environnementParDefaut() {
        // Arrange : APP_ENV absent

        // Act
        Configuration config =
                Configuration.charger(variables, parametres);

        // Assert
        assertAll(
                () -> assertEquals("dev", config.environnement()),
                () -> assertEquals(Path.of("Sauvegarde.txt"), config.donnees()),
                () -> assertEquals(Path.of("export"), config.exports())
        );
    }

    @Test
    @DisplayName("Le fichier de l'environnement remplace la configuration de base")
    void environnementRemplaceBase() {
        // Arrange
        variables.put("APP_ENV", "test");

        // Act
        Configuration config =
                Configuration.charger(variables, parametres);

        // Assert
        assertEquals("https://test.rapports.example.com",
                config.rapportsUrl());
    }

    @Test
    @DisplayName("Les variables d'environnement sont prioritaires sur les fichiers")
    void variablesPrioritairesSurFichiers() {
        // Arrange
        variables.put("APP_ENV", "test");
        variables.put("TASKFLOW_DONNEES", "donnees-test.txt");
        variables.put("TASKFLOW_EXPORTS", "exports-test");
        variables.put("RAPPORTS_URL", "https://variable.example.com");

        // Act
        Configuration config =
                Configuration.charger(variables, parametres);

        // Assert
        assertAll(
                () -> assertEquals(Path.of("donnees-test.txt"), config.donnees()),
                () -> assertEquals(Path.of("exports-test"), config.exports()),
                () -> assertEquals("https://variable.example.com",
                        config.rapportsUrl())
        );
    }

    @Test
    @DisplayName("Les paramètres JVM sont prioritaires sur les variables d'environnement")
    void parametresJvmPrioritaires() {
        // Arrange
        variables.put("TASKFLOW_DONNEES", "variable.txt");
        variables.put("TASKFLOW_EXPORTS", "exports-variable");
        variables.put("RAPPORTS_URL", "https://variable.example.com");

        parametres.setProperty("taskflow.donnees", "jvm.txt");
        parametres.setProperty("taskflow.exports", "exports-jvm");
        parametres.setProperty("rapports.url", "https://jvm.example.com");

        // Act
        Configuration config =
                Configuration.charger(variables, parametres);

        // Assert
        assertAll(
                () -> assertEquals(Path.of("jvm.txt"), config.donnees()),
                () -> assertEquals(Path.of("exports-jvm"), config.exports()),
                () -> assertEquals("https://jvm.example.com",
                        config.rapportsUrl())
        );
    }

    @Test
    @DisplayName("Une clé secrète absente est refusée")
    void secretAbsentRefuse() {
        // Arrange
        variables.remove("RAPPORTS_CLE");

        // Act
        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class,
                () -> Configuration.charger(variables, parametres));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    @Test
    @DisplayName("Une clé secrète vide est refusée")
    void secretVideRefuse() {
        // Arrange
        variables.put("RAPPORTS_CLE", "");

        // Act
        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class,
                () -> Configuration.charger(variables, parametres));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    @Test
    @DisplayName("Un environnement inconnu est refusé")
    void environnementInconnuRefuse() {
        // Arrange
        variables.put("APP_ENV", "inconnu");

        // Act
        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class,
                () -> Configuration.charger(variables, parametres));

        // Assert
        assertTrue(erreur.getMessage().contains("APP_ENV"));
    }

    @Test
    @DisplayName("Une URL facultative vide utilise celle de l'environnement")
    void urlVideUtiliseFichier() {
        // Arrange
        variables.put("APP_ENV", "prod");
        variables.put("RAPPORTS_URL", "");

        // Act
        Configuration config =
                Configuration.charger(variables, parametres);

        // Assert
        assertEquals("https://prod.rapports.example.com",
                config.rapportsUrl());
    }

    @Test
    @DisplayName("Un paramètre JVM vide utilise la valeur de l'environnement")
    void parametreJvmVideUtiliseFichier() {
        // Arrange
        variables.put("APP_ENV", "test");
        parametres.setProperty("rapports.url", "");

        // Act
        Configuration config =
                Configuration.charger(variables, parametres);

        // Assert
        assertEquals("https://test.rapports.example.com",
                config.rapportsUrl());
    }

    @Test
    @DisplayName("Des chemins vides utilisent les valeurs par défaut")
    void cheminsVidesUtilisentValeursParDefaut() {
        // Arrange
        variables.put("TASKFLOW_DONNEES", "");
        parametres.setProperty("taskflow.exports", "  ");

        // Act
        Configuration config =
                Configuration.charger(variables, parametres);

        // Assert
        assertAll(
                () -> assertEquals(Path.of("Sauvegarde.txt"), config.donnees()),
                () -> assertEquals(Path.of("export"), config.exports())
        );
    }
}
