package com.mycompany.mideation.monitoring;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDatabaseReader {

    private static final String URL =
            "jdbc:postgresql://ep-wild-credit-aqie09pe-pooler.c-8.us-east-1.aws.neon.tech:5432/neondb?sslmode=require";
    private static final String USER = "neondb_owner";
    private static final String PASSWORD = "npg_2lIRsfruo5vD";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            AppEventRegistry.record("DATABASE", "PostgreSQL JDBC driver not available: " + e.getMessage());
        }
    }

    public Map<String, Object> readSummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("connected", false);
        summary.put("totalNodes", 0);
        summary.put("totalRules", 0);
        summary.put("collectors", 0);
        summary.put("gateways", 0);
        summary.put("latestNodeId", null);
        summary.put("latestRuleId", null);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            summary.put("connected", true);
            summary.put("databaseProduct", conn.getMetaData().getDatabaseProductName());

            summary.put("totalNodes", queryInt(stmt, "SELECT COUNT(*) FROM nodes"));
            summary.put("totalRules", queryInt(stmt, "SELECT COUNT(*) FROM mediation_rules"));
            summary.put("collectors", queryInt(stmt,
                    "SELECT COUNT(*) FROM nodes WHERE LOWER(name) LIKE '%msc%' OR LOWER(name) LIKE '%sms%' OR LOWER(name) LIKE '%pgw%'"));
            summary.put("gateways", queryInt(stmt,
                    "SELECT COUNT(*) FROM nodes WHERE NOT (LOWER(name) LIKE '%msc%' OR LOWER(name) LIKE '%sms%' OR LOWER(name) LIKE '%pgw%')"));
            summary.put("latestNodeId", queryNullableInt(stmt, "SELECT MAX(id) FROM nodes"));
            summary.put("latestRuleId", queryNullableInt(stmt, "SELECT MAX(id) FROM mediation_rules"));
        } catch (Exception e) {
            summary.put("error", e.getMessage());
            AppEventRegistry.record("DATABASE", "Dashboard database read failed: " + e.getMessage());
        }

        return summary;
    }

    private int queryInt(Statement stmt, String sql) throws Exception {
        Integer value = queryNullableInt(stmt, sql);
        return value == null ? 0 : value;
    }

    private Integer queryNullableInt(Statement stmt, String sql) throws Exception {
        try (ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int value = rs.getInt(1);
                return rs.wasNull() ? null : value;
            }
        }
        return null;
    }
}
