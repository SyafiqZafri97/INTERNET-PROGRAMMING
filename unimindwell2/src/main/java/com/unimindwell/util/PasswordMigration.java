package com.unimindwell.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * One-off utility to migrate plaintext passwords to BCrypt hashes.
 * Usage: set env DB_JDBC_URL, DB_USERNAME, DB_PASSWORD (optional fallbacks used),
 * then run via: mvn -DskipTests package exec:java -Dexec.mainClass=com.unimindwell.util.PasswordMigration
 */
public class PasswordMigration {

    public static void main(String[] args) throws Exception {
        String jdbc = System.getenv("DB_JDBC_URL");
        if (jdbc == null || jdbc.isBlank()) jdbc = "jdbc:mysql://localhost:3306/unimindwell_db";

        String dbUser = System.getenv("DB_USERNAME");
        if (dbUser == null || dbUser.isBlank()) dbUser = "root";

        String dbPass = System.getenv("DB_PASSWORD");
        if (dbPass == null) dbPass = "root123";

        System.out.println("Connecting to: " + jdbc + " as " + dbUser);

        try (Connection conn = DriverManager.getConnection(jdbc, dbUser, dbPass)) {

            String select = "SELECT user_id, password FROM users WHERE password IS NOT NULL AND password NOT LIKE '$2a$%'";
            String update = "UPDATE users SET password=? WHERE user_id=?";

            BCryptPasswordEncoder enc = new BCryptPasswordEncoder();

            int migrated = 0;

            try (PreparedStatement psSel = conn.prepareStatement(select);
                 ResultSet rs = psSel.executeQuery()) {

                while (rs.next()) {
                    long id = rs.getLong("user_id");
                    String plain = rs.getString("password");
                    if (plain == null || plain.isBlank()) continue;

                    String hashed = enc.encode(plain);

                    try (PreparedStatement psUpd = conn.prepareStatement(update)) {
                        psUpd.setString(1, hashed);
                        psUpd.setLong(2, id);
                        psUpd.executeUpdate();
                    }

                    System.out.println("Migrated user_id=" + id);
                    migrated++;
                }
            }

            System.out.println("Migration complete. Total migrated=" + migrated);
        }
    }
}
