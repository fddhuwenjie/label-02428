package com.smartdata.dto;

import lombok.Data;

@Data
public class TableColumn {
    private String columnName;
    private String dataType;
    private String columnType;
    private String isNullable;
    private String columnKey;
    private String columnDefault;
    private String extra;
    private String columnComment;
}
