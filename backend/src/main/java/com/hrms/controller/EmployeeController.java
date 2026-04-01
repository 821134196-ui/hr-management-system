package com.hrms.controller;

import com.hrms.dto.PageResult;
import com.hrms.dto.Result;
import com.hrms.entity.Employee;
import com.hrms.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public Result<List<Employee>> list() {
        return Result.success(employeeService.findAll());
    }

    @GetMapping("/page")
    public Result<PageResult<Employee>> page(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String empNo,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Employee> result = employeeService.search(name, empNo, departmentId, status, page, size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        return employeeService.findById(id)
                .map(Result::success)
                .orElse(Result.error(404, "员工不存在"));
    }

    @PostMapping
    public Result<Employee> create(@RequestBody Employee employee) {
        try {
            Employee saved = employeeService.save(employee);
            return Result.success(saved);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Employee> update(@PathVariable Long id, @RequestBody Employee employee) {
        try {
            employee.setId(id);
            Employee saved = employeeService.save(employee);
            return Result.success(saved);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            employeeService.deleteById(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", employeeService.count());
        stats.put("active", employeeService.countByStatus("在职"));
        stats.put("trial", employeeService.countByStatus("试用期"));
        stats.put("resigned", employeeService.countByStatus("离职"));
        return Result.success(stats);
    }
}
