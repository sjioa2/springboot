package com.sjioa2.taskflow.user;

import com.sjioa2.taskflow.infrastructure.user.Pbkdf2PasswordHasher;
import liquibase.Contexts;
import liquibase.Liquibase;
import liquibase.LabelExpression;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
class SuperAdminBootstrapLiquibaseIntegrationTests {
    private static final String BOOTSTRAP_PASSWORD = "test-only-bootstrap-password";

    @Container
    private static final MSSQLServerContainer<?> SQL_SERVER =
            new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();

    @Test
    void freshDatabaseGetsHashedSuperAdminAndRestartsPreserveIt() throws Exception {
        String database = createDatabase();

        runMigrations(database, true, BOOTSTRAP_PASSWORD, false, false);

        String firstHash;
        try (Connection connection = openConnection(database);
                PreparedStatement query = connection.prepareStatement("""
                        SELECT id, email, display_name, password_hash, status, must_change_password
                        FROM task_flow.users
                        """);
                ResultSet result = query.executeQuery()) {
            assertTrue(result.next());
            assertEquals("system@taskflow.com", result.getString("email"));
            assertEquals("Super Admin", result.getString("display_name"));
            assertEquals(1, result.getInt("status"));
            assertTrue(result.getBoolean("must_change_password"));
            UUID userId = UUID.fromString(result.getString("id"));
            firstHash = result.getString("password_hash");
            assertTrue(new Pbkdf2PasswordHasher().matches(BOOTSTRAP_PASSWORD, firstHash));
            assertFalse(result.next());

            try (PreparedStatement roleQuery = connection.prepareStatement(
                    "SELECT role_code FROM task_flow.user_roles WHERE user_id = ?")) {
                roleQuery.setObject(1, userId);
                try (ResultSet role = roleQuery.executeQuery()) {
                    assertTrue(role.next());
                    assertEquals("SUPER_ADMIN", role.getString("role_code"));
                    assertFalse(role.next());
                }
            }
        }

        try (Connection connection = openConnection(database);
                PreparedStatement update = connection.prepareStatement(
                        "UPDATE task_flow.users SET password_hash = N'operator-updated-hash'")) {
            update.executeUpdate();
        }
        runMigrations(database, true, BOOTSTRAP_PASSWORD, false, false);

        try (Connection connection = openConnection(database);
                Statement query = connection.createStatement();
                ResultSet result = query.executeQuery(
                        "SELECT COUNT(*), MAX(password_hash) FROM task_flow.users")) {
            assertTrue(result.next());
            assertEquals(1, result.getInt(1));
            assertEquals("operator-updated-hash", result.getString(2));
        }
    }

    @Test
    void existingUsersArePreservedAndDoNotReceiveBootstrapRole() throws Exception {
        String database = createDatabase();
        runMigrations(database, false, "", false, false);

        UUID userId = UUID.randomUUID();
        try (Connection connection = openConnection(database);
                PreparedStatement userInsert = connection.prepareStatement("""
                        INSERT INTO task_flow.users
                            (id, email, display_name, password_hash, status, time_zone, locale, theme,
                             email_notifications_enabled, push_notifications_enabled, created_at, updated_at)
                        VALUES (?, N'existing@example.com', N'Existing User', N'existing-hash', 1,
                                N'UTC', N'en-US', N'system', 1, 1, SYSDATETIMEOFFSET(), SYSDATETIMEOFFSET())
                        """);
                PreparedStatement roleInsert = connection.prepareStatement("""
                        INSERT INTO task_flow.user_roles (user_id, role_code) VALUES (?, N'END_USER')
                        """)) {
            userInsert.setObject(1, userId);
            userInsert.executeUpdate();
            roleInsert.setObject(1, userId);
            roleInsert.executeUpdate();
        }

        runMigrations(database, true, BOOTSTRAP_PASSWORD, false, false);

        try (Connection connection = openConnection(database);
                Statement query = connection.createStatement();
                ResultSet result = query.executeQuery("""
                        SELECT COUNT(*), MAX(email), MAX(password_hash)
                        FROM task_flow.users
                        """)) {
            assertTrue(result.next());
            assertEquals(1, result.getInt(1));
            assertEquals("existing@example.com", result.getString(2));
            assertEquals("existing-hash", result.getString(3));
        }
        try (Connection connection = openConnection(database);
                PreparedStatement query = connection.prepareStatement("""
                        SELECT role_code
                        FROM task_flow.user_roles
                        WHERE user_id = ?
                        """)) {
            query.setObject(1, userId);
            try (ResultSet result = query.executeQuery()) {
                assertTrue(result.next());
                assertEquals("END_USER", result.getString(1));
                assertFalse(result.next());
            }
        }
    }

    @Test
    void productionBootstrapRequiresExplicitAuthorization() throws Exception {
        String database = createDatabase();

        runMigrations(database, true, "", true, true);
        assertEquals(0, userCount(database));

        runMigrations(database, true, BOOTSTRAP_PASSWORD, true, false);
        assertEquals(0, userCount(database));

        runMigrations(database, true, BOOTSTRAP_PASSWORD, true, true);
        assertEquals(1, userCount(database));
    }

    private static String createDatabase() throws Exception {
        String name = "bootstrap_" + UUID.randomUUID().toString().replace("-", "");
        try (Connection connection = openConnection("master");
                Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE [" + name + "]");
        }
        try (Connection connection = openConnection(name);
                Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA [task_flow]");
        }
        return name;
    }

    private static void runMigrations(
            String databaseName,
            boolean enabled,
            String password,
            boolean production,
            boolean productionAuthorized)
            throws Exception {
        try (Connection connection = openConnection(databaseName)) {
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase(
                    "db/changelog/db.changelog-master.yaml", new ClassLoaderResourceAccessor(), database);
            liquibase.setChangeLogParameter("bootstrap-admin-enabled", Boolean.toString(enabled));
            liquibase.setChangeLogParameter("bootstrap-admin-password", password);
            liquibase.setChangeLogParameter("bootstrap-admin-production", Boolean.toString(production));
            liquibase.setChangeLogParameter(
                    "bootstrap-admin-production-authorized", Boolean.toString(productionAuthorized));
            String previousPassword = System.getProperty("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD");
            if (password.isBlank()) {
                System.clearProperty("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD");
            } else {
                System.setProperty("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD", password);
            }
            try {
                liquibase.update(new Contexts(), new LabelExpression());
            } finally {
                if (previousPassword == null) {
                    System.clearProperty("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD");
                } else {
                    System.setProperty("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD", previousPassword);
                }
                liquibase.close();
            }
        }
    }

    private static int userCount(String databaseName) throws Exception {
        try (Connection connection = openConnection(databaseName);
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM task_flow.users")) {
            result.next();
            return result.getInt(1);
        }
    }

    private static Connection openConnection(String databaseName) throws Exception {
        String baseUrl = SQL_SERVER.getJdbcUrl();
        String url = baseUrl.contains("databaseName=")
                ? baseUrl.replaceFirst("databaseName=[^;]+", "databaseName=" + databaseName)
                : baseUrl + ";databaseName=" + databaseName;
        return DriverManager.getConnection(url, SQL_SERVER.getUsername(), SQL_SERVER.getPassword());
    }
}
