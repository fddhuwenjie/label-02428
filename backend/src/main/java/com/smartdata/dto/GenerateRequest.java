package com.smartdata.dto;

import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class GenerateRequest {
    @NotNull(message = "连接ID不能为空")
    private Long connectionId;
    @NotBlank(message = "数据库名不能为空")
    private String databaseName;
    @NotBlank(message = "表名不能为空")
    private String tableName;
    @NotNull(message = "生成数量不能为空")
    @Min(value = 1, message = "生成数量至少为1")
    private Integer count;
}
