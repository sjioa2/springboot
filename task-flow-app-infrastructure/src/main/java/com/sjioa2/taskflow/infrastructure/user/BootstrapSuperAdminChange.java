package com.sjioa2.taskflow.infrastructure.user;

import com.sjioa2.taskflow.core.user.PasswordHasher;
import liquibase.change.custom.CustomSqlChange;
import liquibase.database.Database;
import liquibase.exception.CustomChangeException;
import liquibase.exception.ValidationErrors;
import liquibase.resource.ResourceAccessor;
import liquibase.statement.DatabaseFunction;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.InsertStatement;
import org.jspecify.annotations.NullMarked;

import java.util.UUID;

@NullMarked
public class BootstrapSuperAdminChange implements CustomSqlChange {
    @Override
    public SqlStatement[] generateStatements(Database database) throws CustomChangeException {
        String password = System.getProperty("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD");
        if (password == null || password.isBlank()) {
            password = System.getenv("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD");
        }
        if (password == null || password.isBlank()) {
            throw new CustomChangeException("A bootstrap password must be provisioned");
        }
        if (password.length() < 12 || password.length() > 128) {
            throw new CustomChangeException("The bootstrap password must be between 12 and 128 characters");
        }

        PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();
        UUID userId = UUID.randomUUID();
        String passwordHash = passwordHasher.hash(password);
        InsertStatement userInsert = new InsertStatement(null, "task_flow", "users")
                .addColumnValue("id", userId.toString())
                .addColumnValue("email", "system@taskflow.com")
                .addColumnValue("display_name", "Super Admin")
                .addColumnValue("password_hash", passwordHash)
                .addColumnValue("status", 1)
                .addColumnValue("time_zone", "UTC")
                .addColumnValue("locale", "en-US")
                .addColumnValue("theme", "system")
                .addColumnValue("email_notifications_enabled", true)
                .addColumnValue("push_notifications_enabled", true)
                .addColumnValue("must_change_password", true)
                .addColumnValue("created_at", new DatabaseFunction("SYSDATETIMEOFFSET()"))
                .addColumnValue("updated_at", new DatabaseFunction("SYSDATETIMEOFFSET()"));
        InsertStatement roleInsert = new InsertStatement(null, "task_flow", "user_roles")
                .addColumnValue("user_id", userId.toString())
                .addColumnValue("role_code", "SUPER_ADMIN");
        return new SqlStatement[]{userInsert, roleInsert};
    }

    @Override
    public String getConfirmationMessage() {
        return "Initialized the first TaskFlow super administrator";
    }

    @Override
    public void setUp() {
        // Liquibase does not require additional setup for this custom change.
    }

    @Override
    public void setFileOpener(ResourceAccessor resourceAccessor) {
        // This change does not read external files.
    }

    @Override
    public ValidationErrors validate(Database database) {
        return new ValidationErrors();
    }
}
