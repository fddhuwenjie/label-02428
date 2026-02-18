package com.smartdata.service;

import com.smartdata.dto.TableColumn;
import com.smartdata.dto.TableInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DatabaseService {
    private final ConnectionService connectionService;

    public List<String> listDatabases(Long connectionId) {
        List<String> databases = new ArrayList<>();
        try (Connection conn = connectionService.getConnection(connectionId);
             ResultSet rs = conn.getMetaData().getCatalogs()) {
            while (rs.next()) {
                String dbName = rs.getString("TABLE_CAT");
                // 过滤系统数据库
                if (!dbName.equals("information_schema") && !dbName.equals("mysql") 
                    && !dbName.equals("performance_schema") && !dbName.equals("sys")) {
                    databases.add(dbName);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("获取数据库列表失败: " + e.getMessage());
        }
        return databases;
    }

    public List<TableInfo> listTables(Long connectionId, String databaseName) {
        List<TableInfo> tables = new ArrayList<>();
        String sql = "SELECT TABLE_NAME, TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = ?";
        
        try (Connection conn = connectionService.getConnection(connectionId);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, databaseName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TableInfo table = new TableInfo();
                    table.setTableName(rs.getString("TABLE_NAME"));
                    table.setTableComment(rs.getString("TABLE_COMMENT"));
                    tables.add(table);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("获取表列表失败: " + e.getMessage());
        }
        return tables;
    }

    public List<TableColumn> getTableColumns(Long connectionId, String databaseName, String tableName) {
        List<TableColumn> columns = new ArrayList<>();
        String sql = "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, IS_NULLABLE, COLUMN_KEY, " +
                    "COLUMN_DEFAULT, EXTRA, COLUMN_COMMENT " +
                    "FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? " +
                    "ORDER BY ORDINAL_POSITION";
        
        try (Connection conn = connectionService.getConnection(connectionId);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, databaseName);
            ps.setString(2, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TableColumn col = new TableColumn();
                    col.setColumnName(rs.getString("COLUMN_NAME"));
                    col.setDataType(rs.getString("DATA_TYPE"));
                    col.setColumnType(rs.getString("COLUMN_TYPE"));
                    col.setIsNullable(rs.getString("IS_NULLABLE"));
                    col.setColumnKey(rs.getString("COLUMN_KEY"));
                    col.setColumnDefault(rs.getString("COLUMN_DEFAULT"));
                    col.setExtra(rs.getString("EXTRA"));
                    col.setColumnComment(rs.getString("COLUMN_COMMENT"));
                    columns.add(col);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("获取表结构失败: " + e.getMessage());
        }
        return columns;
    }
}
