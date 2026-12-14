package com.contest.project.controller;

import com.contest.common.Result;
import com.contest.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("project pong");
    }

    /**
     * 上传作品
     */
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestBody Map<String, Object> body) {
        return Result.ok(projectService.getName(), body);
    }

    /**
     * 作品新版本
     */
    @PostMapping("/{id}/version")
    public Result<Map<String, Object>> newVersion(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        return Result.ok(Map.of("projectId", id, "service", projectService.getName()));
    }

    /**
     * 作品详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        return Result.ok(Map.of("id", id, "service", projectService.getName()));
    }

    /**
     * 作品版本列表
     */
    @GetMapping("/{id}/versions")
    public Result<List<Map<String, Object>>> getVersions(@PathVariable Long id) {
        return Result.ok(List.of());
    }
}
