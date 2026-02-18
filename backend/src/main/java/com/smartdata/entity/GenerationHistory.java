package com.smartdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("generation_history")
public class GenerationHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long connectionId;
    private String databaseName;
    private String tableName;
    private Integer recordCount;
    private Integer status;
    private String errorMessage;
    private Long userId;
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
