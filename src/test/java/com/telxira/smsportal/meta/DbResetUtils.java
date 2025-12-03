package com.telxira.smsportal.meta;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Component
public class DbResetUtils {

    private static JdbcTemplate jdbcTemplate;

    private final static String SQL_SCRIPTS_PATH = "src/test/resources/scripts/CdrControllerTest.sql";

    private static final List<String> TABLES_TO_CLEAN = List.of(
            "meta_account",
            "meta_destination_filter",
            "meta_message",
            "meta_message_campaign",
            "meta_message_last_fetch_time",
            "meta_message_rate",
            "meta_message_status",
            "meta_phone_number",
            "meta_price_list",
            "meta_target",
            "meta_template",
            "meta_tenant",
            "pricing",
            "pricing_banned_country",
            "whatsapp_price_list_monthly_fee"
    );

    public DbResetUtils(JdbcTemplate jdbcTemplate) {
        DbResetUtils.jdbcTemplate = jdbcTemplate;
    }

    public static void restoreDefaultDataBaseState() {
        if (jdbcTemplate == null) {
            throw new IllegalStateException("JdbcTemplate is not initialized. Check is Spring is run.");
        }

        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0;");
        for (String table : TABLES_TO_CLEAN) {
            jdbcTemplate.execute("TRUNCATE TABLE " + table);
        }
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1;");

        loadSqlScript(SQL_SCRIPTS_PATH);
    }

    private static void loadSqlScript(String filePath) {
        try {
            String sql = new String(Files.readAllBytes(Paths.get(filePath)));
            String[] sqlStatements = sql.split(";");
            for (String statement : sqlStatements) {
                if (!statement.trim().isEmpty()) {
                    jdbcTemplate.execute(statement.trim());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error execution Sql: " + filePath, e);
        }
    }
}
