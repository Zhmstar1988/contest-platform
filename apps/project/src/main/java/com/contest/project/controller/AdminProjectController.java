package com.contest.project.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/project")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminProjectController {

    private final ProjectService projectService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 全部作品列表（分页）
     */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }

    /**
     * 归档作品
     */
    @PostMapping("/{id}/archive")
    public Result<Void> archive(@PathVariable Long id) {
        return Result.ok();
    }
}
