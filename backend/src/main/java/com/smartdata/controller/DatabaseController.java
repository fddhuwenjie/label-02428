package com.smartdata.controller;

import com.smartdata.common.Result;
import com.smartdata.dto.TableColumn;
import com.smartdata.dto.TableInfo;
import com.smartdata.service.DatabaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/database")
@RequiredArgsConstructor
public class DatabaseController {
    private final DatabaseService databaseService;

    @GetMapping("/{connectionId}/databases")
    public Result<List<String>> listDatabases(@PathVariable Long connectionId) {
        try {
            return Result.success(databaseService.listDatabases(connectionId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{connectionId}/{databaseName}/tables")
    public Result<List<TableInfo>> listTables(@PathVariable Long connectionId, 
                                               @PathVariable String databaseName) {
        try {
            return Result.success(databaseService.listTables(connectionId, databaseName));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{connectionId}/{databaseName}/{tableName}/columns")
    public Result<List<TableColumn>> getColumns(@PathVariable Long connectionId,
                                                 @PathVariable String databaseName,
                                                 @PathVariable String tableName) {
        try {
            return Result.success(databaseService.getTableColumns(connectionId, databaseName, tableName));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
