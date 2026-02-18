package com.smartdata.service;

import cn.hutool.core.util.RandomUtil;
import com.smartdata.dto.GenerateRequest;
import com.smartdata.dto.TableColumn;
import com.smartdata.entity.GenerationHistory;
import com.smartdata.mapper.GenerationHistoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataGeneratorService {
    private final ConnectionService connectionService;
    private final DatabaseService databaseService;
    private final GenerationHistoryMapper historyMapper;

    private static final String[] NAMES = {"张三", "李四", "王五", "赵六", "钱七", "孙八", "周九", "吴十"};
    private static final String[] EMAILS = {"gmail.com", "qq.com", "163.com", "outlook.com"};
    private static final String[] CATEGORIES = {"电子产品", "服装", "食品", "家居", "图书"};

    public int generateData(GenerateRequest request, Long userId) {
        GenerationHistory history = new GenerationHistory();
        history.setConnectionId(request.getConnectionId());
        history.setDatabaseName(request.getDatabaseName());
        history.setTableName(request.getTableName());
        history.setRecordCount(request.getCount());
        history.setUserId(userId);

        try {
            List<TableColumn> columns = databaseService.getTableColumns(
                request.getConnectionId(), request.getDatabaseName(), request.getTableName());
            
            // 过滤自增列
            List<TableColumn> insertColumns = columns.stream()
                .filter(c -> !c.getExtra().contains("auto_increment"))
                .collect(Collectors.toList());

            if (insertColumns.isEmpty()) {
                throw new RuntimeException("没有可插入的列");
            }

            int inserted = batchInsert(request, insertColumns);
            
            history.setStatus(1);
            history.setRecordCount(inserted);
            historyMapper.insert(history);
            
            return inserted;
        } catch (Exception e) {
            log.error("数据生成失败", e);
            history.setStatus(0);
            history.setErrorMessage(e.getMessage());
            historyMapper.insert(history);
            throw new RuntimeException("数据生成失败: " + e.getMessage());
        }
    }

    private int batchInsert(GenerateRequest request, List<TableColumn> columns) throws SQLException {
        String columnNames = columns.stream()
            .map(TableColumn::getColumnName)
            .collect(Collectors.joining(", "));
        String placeholders = columns.stream()
            .map(c -> "?")
            .collect(Collectors.joining(", "));
        
        String sql = String.format("INSERT INTO %s.%s (%s) VALUES (%s)",
            request.getDatabaseName(), request.getTableName(), columnNames, placeholders);

        try (Connection conn = connectionService.getConnection(request.getConnectionId());
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            int batchSize = 100;
            int count = 0;

            for (int i = 0; i < request.getCount(); i++) {
                for (int j = 0; j < columns.size(); j++) {
                    Object value = generateValue(columns.get(j));
                    ps.setObject(j + 1, value);
                }
                ps.addBatch();
                count++;

                if (count % batchSize == 0) {
                    ps.executeBatch();
                }
            }

            if (count % batchSize != 0) {
                ps.executeBatch();
            }
            
            conn.commit();
            return count;
        }
    }

    private Object generateValue(TableColumn column) {
        String dataType = column.getDataType().toLowerCase();
        String columnType = column.getColumnType().toLowerCase();
        String columnName = column.getColumnName().toLowerCase();
        String columnKey = column.getColumnKey();
        
        // 唯一键需要生成唯一值
        boolean isUnique = "UNI".equals(columnKey) || columnName.contains("username") || columnName.contains("order_no");

        // 根据列名智能生成
        if (columnName.contains("name") || columnName.contains("username")) {
            String base = NAMES[RandomUtil.randomInt(NAMES.length)];
            return isUnique ? base + "_" + System.nanoTime() % 100000000 : base + RandomUtil.randomInt(1000);
        }
        if (columnName.contains("email")) {
            return RandomUtil.randomString(8).toLowerCase() + System.nanoTime() % 10000 + "@" + EMAILS[RandomUtil.randomInt(EMAILS.length)];
        }
        if (columnName.contains("phone") || columnName.contains("mobile")) {
            return "1" + RandomUtil.randomNumbers(10);
        }
        if (columnName.contains("order_no") || columnName.contains("orderno")) {
            return "ORD" + System.nanoTime();
        }
        if (columnName.contains("category")) {
            return CATEGORIES[RandomUtil.randomInt(CATEGORIES.length)];
        }

        // 根据数据类型生成
        switch (dataType) {
            case "varchar":
            case "char":
                int length = extractLength(columnType, 20);
                String str = RandomUtil.randomString(Math.min(length - 8, 12));
                return isUnique ? str + System.nanoTime() % 100000000 : str;
            case "text":
            case "longtext":
            case "mediumtext":
                return "测试文本内容_" + RandomUtil.randomString(30);
            case "int":
            case "integer":
            case "smallint":
            case "mediumint":
                return RandomUtil.randomInt(1, 10000);
            case "bigint":
                return RandomUtil.randomLong(1, 1000000);
            case "tinyint":
                if (columnName.contains("status") || columnName.contains("is_")) {
                    return RandomUtil.randomInt(0, 2);
                }
                return RandomUtil.randomInt(0, 128);
            case "decimal":
            case "double":
            case "float":
                return RandomUtil.randomDouble(1, 10000, 2, null);
            case "datetime":
            case "timestamp":
                return LocalDateTime.now().minusDays(RandomUtil.randomInt(365))
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            case "date":
                return LocalDateTime.now().minusDays(RandomUtil.randomInt(365))
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            case "time":
                return String.format("%02d:%02d:%02d", 
                    RandomUtil.randomInt(24), RandomUtil.randomInt(60), RandomUtil.randomInt(60));
            case "enum":
                List<String> enumValues = extractEnumValues(columnType);
                return enumValues.isEmpty() ? null : enumValues.get(RandomUtil.randomInt(enumValues.size()));
            case "json":
                return "{}";
            default:
                return RandomUtil.randomString(10);
        }
    }

    private int extractLength(String columnType, int defaultLength) {
        Pattern pattern = Pattern.compile("\\((\\d+)\\)");
        Matcher matcher = pattern.matcher(columnType);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return defaultLength;
    }

    private List<String> extractEnumValues(String columnType) {
        List<String> values = new ArrayList<>();
        Pattern pattern = Pattern.compile("'([^']+)'");
        Matcher matcher = pattern.matcher(columnType);
        while (matcher.find()) {
            values.add(matcher.group(1));
        }
        return values;
    }

    public List<GenerationHistory> getHistory(Long userId) {
        return historyMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GenerationHistory>()
                .eq(GenerationHistory::getUserId, userId)
                .orderByDesc(GenerationHistory::getCreatedAt)
                .last("LIMIT 50")
        );
    }

    public List<java.util.Map<String, Object>> previewData(GenerateRequest request) {
        List<TableColumn> columns = databaseService.getTableColumns(
            request.getConnectionId(), request.getDatabaseName(), request.getTableName());
        
        List<TableColumn> insertColumns = columns.stream()
            .filter(c -> !c.getExtra().contains("auto_increment"))
            .collect(Collectors.toList());

        List<java.util.Map<String, Object>> result = new ArrayList<>();
        int previewCount = Math.min(request.getCount(), 10);
        
        for (int i = 0; i < previewCount; i++) {
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            for (TableColumn col : insertColumns) {
                row.put(col.getColumnName(), generateValue(col));
            }
            result.add(row);
        }
        return result;
    }
}
