package com.smartdata.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartdata.dto.ConnectionRequest;
import com.smartdata.entity.DbConnection;
import com.smartdata.mapper.DbConnectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConnectionService extends ServiceImpl<DbConnectionMapper, DbConnection> {

    public List<DbConnection> listConnections(Long userId) {
        return list(new LambdaQueryWrapper<DbConnection>()
            .eq(DbConnection::getUserId, userId)
            .orderByDesc(DbConnection::getCreatedAt));
    }

    public DbConnection saveConnection(ConnectionRequest request, Long userId) {
        DbConnection conn = new DbConnection();
        conn.setId(request.getId());
        conn.setName(request.getName());
        conn.setHost(request.getHost());
        conn.setPort(request.getPort());
        conn.setUsername(request.getUsername());
        conn.setPassword(request.getPassword());
        conn.setDatabaseName(request.getDatabaseName());
        conn.setUserId(userId);
        conn.setStatus(1);
        saveOrUpdate(conn);
        return conn;
    }

    public boolean testConnection(ConnectionRequest request) {
        String url = String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true",
            request.getHost(), request.getPort(), request.getDatabaseName() != null ? request.getDatabaseName() : "");
        
        try (Connection conn = DriverManager.getConnection(url, request.getUsername(), request.getPassword())) {
            return conn.isValid(5);
        } catch (Exception e) {
            throw new RuntimeException("连接失败: " + e.getMessage());
        }
    }

    public Connection getConnection(Long connectionId) {
        DbConnection dbConn = getById(connectionId);
        if (dbConn == null) {
            throw new RuntimeException("连接配置不存在");
        }
        
        String url = String.format("jdbc:mysql://%s:%d?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true",
            dbConn.getHost(), dbConn.getPort());
        
        try {
            return DriverManager.getConnection(url, dbConn.getUsername(), dbConn.getPassword());
        } catch (Exception e) {
            throw new RuntimeException("连接数据库失败: " + e.getMessage());
        }
    }
}
