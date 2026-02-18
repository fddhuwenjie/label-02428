package com.smartdata.dto;

import lombok.Data;
import java.util.List;

@Data
public class TableInfo {
    private String tableName;
    private String tableComment;
    private List<TableColumn> columns;
}
