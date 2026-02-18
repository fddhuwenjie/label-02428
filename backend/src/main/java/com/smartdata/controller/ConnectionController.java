package com.smartdata.controller;

import com.smartdata.common.Result;
import com.smartdata.dto.ConnectionRequest;
import com.smartdata.entity.DbConnection;
import com.smartdata.service.ConnectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/connections")
@RequiredArgsConstructor
public class ConnectionController {
    private final ConnectionService connectionService;

    @GetMapping
    public Result<List<DbConnection>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(connectionService.listConnections(userId));
    }

    @PostMapping
    public Result<DbConnection> save(@Valid @RequestBody ConnectionRequest req, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            return Result.success(connectionService.saveConnection(req, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        connectionService.removeById(id);
        return Result.success();
    }

    @PostMapping("/test")
    public Result<Boolean> test(@Valid @RequestBody ConnectionRequest request) {
        try {
            connectionService.testConnection(request);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
