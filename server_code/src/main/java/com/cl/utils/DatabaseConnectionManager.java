package com.cl.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 数据库连接管理类，使用单例模式
 */
@Component
public class DatabaseConnectionManager {
    
    private static DatabaseConnectionManager instance;
    private DataSource dataSource;
    
    @Autowired
    private DatabaseConnectionManager(DataSource dataSource) {
        this.dataSource = dataSource;
        instance = this;
    }
    
    /**
     * 获取单例实例
     */
    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DatabaseConnectionManager not initialized");
        }
        return instance;
    }
    
    /**
     * 获取数据库连接
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    /**
     * 关闭数据库连接
     */
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}