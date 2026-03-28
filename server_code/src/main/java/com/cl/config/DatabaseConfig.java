package com.cl.config;

import com.cl.utils.DatabaseConnectionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

@Configuration
public class DatabaseConfig {

    @Bean
    @Primary
    public DataSource dataSource() {
        return new DataSource() {
            private final DatabaseConnectionManager connectionManager = DatabaseConnectionManager.getInstance();

            @Override
            public Connection getConnection() throws SQLException {
                return connectionManager.getConnection();
            }

            @Override
            public Connection getConnection(String username, String password) throws SQLException {
                return connectionManager.getConnection();
            }

            @Override
            public <T> T unwrap(Class<T> iface) throws SQLException {
                throw new SQLException("DataSource unwrap not supported");
            }

            @Override
            public boolean isWrapperFor(Class<?> iface) throws SQLException {
                return false;
            }

            @Override
            public PrintWriter getLogWriter() throws SQLException {
                throw new SQLException("getLogWriter not supported");
            }

            @Override
            public void setLogWriter(PrintWriter out) throws SQLException {
                throw new SQLException("setLogWriter not supported");
            }

            @Override
            public void setLoginTimeout(int seconds) throws SQLException {
                throw new SQLException("setLoginTimeout not supported");
            }

            @Override
            public int getLoginTimeout() throws SQLException {
                throw new SQLException("getLoginTimeout not supported");
            }

            @Override
            public Logger getParentLogger() throws SQLFeatureNotSupportedException {
                throw new SQLFeatureNotSupportedException("getParentLogger not supported");
            }
        };
    }
}
