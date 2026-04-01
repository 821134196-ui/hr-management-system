package com.hrms.controller;

import com.hrms.dto.Result;
import com.hrms.entity.Department;
import com.hrms.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    public Result<List<Department>> list() {
        return Result.success(departmentService.findAll());
    }

    @GetMapping("/active")
    public Result<List<Department>> listActive() {
        return Result.success(departmentService.findByStatus(1));
    }

    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable Long id) {
        return departmentService.findById(id)
                .map(Result::success)
                .orElse(Result.error(404, "部门不存在"));
    }

    @PostMapping
    public Result<Department> create(@RequestBody Department department) {
        try {
            Department saved = departmentService.save(department);
            return Result.success(saved);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Department> update(@PathVariable Long id, @RequestBody Department department) {
        try {
            department.setId(id);
            Department saved = departmentService.save(department);
            return Result.success(saved);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            departmentService.deleteById(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/count")
    public Result<Long> count() {
        return Result.success(departmentService.count());
    }
}
