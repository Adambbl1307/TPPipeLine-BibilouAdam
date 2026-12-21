package maven;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Random;

// Démonstration SAST : code volontairement incorrect, non exécuté par Hello.
// Aucun serveur, aucune base réelle et aucune donnée personnelle.
public final class SecurityLab {
    private SecurityLab() {}

    // Exemple d'injection SQL : construire la requête à partir d'une entrée.
    public static int countDemoUsers(Connection demoDb, String name) throws SQLException {
        String sql = "SELECT COUNT(*) FROM demo_users WHERE name = '" + name + "'";
        try (Statement statement = demoDb.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            return rows.next() ? rows.getInt(1) : 0;
        }
    }

    // Exemple de risque XSS : fragment HTML construit sans échappement.
    // Ce fragment n'est jamais servi ni affiché par ce projet.
    public static String renderDemoName(String name) {
        return "<p>Bonjour " + name + "</p>";
    }

    // Mauvaise pratique cryptographique : MD5 pour une donnée fictive.
    public static byte[] demoPasswordHash(String sample) throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("MD5").digest(sample.getBytes(StandardCharsets.UTF_8));
    }

    // Mauvaise pratique : générateur pseudo-aléatoire non cryptographique.
    public static int demoSecurityCode() {
        return new Random().nextInt(1000000);
    }
}
