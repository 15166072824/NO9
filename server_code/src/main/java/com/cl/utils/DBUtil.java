package com.cl.utils;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 数据库连接工具类 - 单例模式
 * 使用静态内部类实现单例，确保线程安全和懒加载
 */
@Component
public class DBUtil {
    
    @Autowired
    private DataSource dataSource;
    
    // 私有构造函数，防止外部实例化
    private DBUtil() {}
    
    // 静态内部类，持有单例实例
    private static class DBUtilHolder {
        private static final DBUtil INSTANCE = new DBUtil();
    }
    
    // 获取单例实例
    public static DBUtil getInstance() {
        return DBUtilHolder.INSTANCE;
    }
    
    // 获取数据库连接
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    // 关闭数据库连接
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // 设置数据源（用于测试或手动配置）
    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }
}