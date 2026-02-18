package com.smartdata.controller;

import com.smartdata.common.Result;
import com.smartdata.dto.GenerateRequest;
import com.smartdata.entity.GenerationHistory;
import com.smartdata.service.DataGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/generator")
@RequiredArgsConstructor
public class GeneratorController {
    private final DataGeneratorService generatorService;

    @PostMapping("/generate")
    public Result<Integer> generate(@Valid @RequestBody GenerateRequest req, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            int count = generatorService.generateData(req, userId);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/history")
    public Result<List<GenerationHistory>> history(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(generatorService.getHistory(userId));
    }

    @PostMapping("/preview")
    public Result<List<java.util.Map<String, Object>>> preview(@Valid @RequestBody GenerateRequest req) {
        try {
            List<java.util.Map<String, Object>> data = generatorService.previewData(req);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
