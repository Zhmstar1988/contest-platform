package com.contest.project.controller;

import com.contest.common.Result;
import com.contest.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/project")
@RequiredArgsConstructor
public class ProjectInternalController {

    private final ProjectService projectService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：获取作品原始信息
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getByIdRaw(@PathVariable Long id) {
        return Result.ok(Map.of("id", id, "service", projectService.getName()));
    }

    /**
     * Feign 内部调用：获取最新版本号
     */
    @GetMapping("/{id}/latest-version")
    public Result<Integer> getLatestVersion(@PathVariable Long id) {
        return Result.ok(1);
    }
}
