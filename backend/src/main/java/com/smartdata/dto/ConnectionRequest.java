package com.smartdata.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ConnectionRequest {
    private Long id;
    @NotBlank(message = "连接名称不能为空")
    private String name;
    @NotBlank(message = "主机地址不能为空")
    private String host;
    @NotNull(message = "端口不能为空")
    private Integer port;
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    private String databaseName;
}
