package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JDBCContext {
    private DataSource dataSource;

    public JDBCContext(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int workWithStatementStrategy(StatementStrategy stmt) throws SQLException {
        try (Connection c = this.dataSource.getConnection();
             PreparedStatement ps = stmt.makePreparedStatement(c)) {
            return ps.executeUpdate();
        }
    }
}
