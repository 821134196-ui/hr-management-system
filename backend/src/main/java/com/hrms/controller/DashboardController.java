package com.hrms.controller;

import com.hrms.dto.Result;
import com.hrms.service.DepartmentService;
import com.hrms.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("employeeCount", employeeService.count());
        stats.put("departmentCount", departmentService.count());
        stats.put("activeCount", employeeService.countByStatus("在职"));
        stats.put("trialCount", employeeService.countByStatus("试用期"));
        stats.put("resignedCount", employeeService.countByStatus("离职"));
        return Result.success(stats);
    }
}
