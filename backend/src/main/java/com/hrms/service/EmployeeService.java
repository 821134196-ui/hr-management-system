package com.hrms.service;

import com.hrms.dto.PageResult;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@org.springframework.context.annotation.DependsOn("departmentService")
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @PostConstruct
    @Transactional
    public void initDefaultEmployees() {
        if (employeeRepository.count() == 0) {
            List<Department> departments = departmentRepository.findAll();
            if (!departments.isEmpty()) {
                int empIndex = 1;
                
                // 首先添加部门负责人为员工
                for (Department dept : departments) {
                    if (dept.getLeader() != null && !dept.getLeader().isEmpty()) {
                        Employee leader = new Employee();
                        leader.setEmpNo("EMP" + String.format("%04d", empIndex++));
                        leader.setName(dept.getLeader());
                        leader.setGender("男");
                        leader.setPhone(dept.getPhone() != null ? dept.getPhone().replace("-", "") : "138" + String.format("%08d", 20000000 + empIndex));
                        leader.setEmail(dept.getLeader() + "@company.com");
                        leader.setAddress("北京市海淀区XX大厦");
                        leader.setDepartmentId(dept.getId());
                        leader.setDepartmentName(dept.getName());
                        leader.setPosition("部门经理");
                        leader.setSalary(new BigDecimal(25000 + empIndex * 1000));
                        leader.setEntryDate(LocalDate.now().minusYears(3).minusMonths(empIndex));
                        leader.setStatus("在职");
                        leader.setEducation("硕士");
                        leader.setUniversity("北京大学");
                        leader.setMajor("管理学");
                        leader.setBirthDate(LocalDate.of(1985, (empIndex % 12) + 1, (empIndex % 28) + 1));
                        employeeRepository.save(leader);
                    }
                }
                
                // 然后添加普通员工
                String[] names = {"张伟", "王芳", "李明", "刘洋", "陈静", "杨帆", "赵婷", "周杰"};
                String[] positions = {"高级工程师", "产品经理", "UI设计师", "运维工程师", "HR专员", "财务主管", "销售经理", "测试工程师"};
                String[] genders = {"男", "女", "男", "男", "女", "男", "女", "男"};
                String[] educations = {"本科", "硕士", "本科", "本科", "本科", "硕士", "本科", "本科"};
                
                for (int i = 0; i < names.length; i++) {
                    Employee emp = new Employee();
                    emp.setEmpNo("EMP" + String.format("%04d", empIndex++));
                    emp.setName(names[i]);
                    emp.setGender(genders[i]);
                    emp.setPhone("138" + String.format("%08d", 10000000 + i));
                    emp.setEmail(names[i] + "@company.com");
                    emp.setAddress("北京市朝阳区XX街道" + (i + 1) + "号");
                    emp.setDepartmentId(departments.get(i % departments.size()).getId());
                    emp.setDepartmentName(departments.get(i % departments.size()).getName());
                    emp.setPosition(positions[i]);
                    emp.setSalary(new BigDecimal(15000 + i * 2000));
                    emp.setEntryDate(LocalDate.now().minusMonths(i * 3));
                    emp.setStatus("在职");
                    emp.setEducation(educations[i]);
                    emp.setUniversity("清华大学");
                    emp.setMajor("计算机科学与技术");
                    emp.setBirthDate(LocalDate.of(1990 + (i % 5), (i % 12) + 1, (i % 28) + 1));
                    employeeRepository.save(emp);
                }
            }
        }
    }

    public List<Employee> findAll() {
        return employeeRepository.findAll(Sort.by(Sort.Direction.DESC, "createTime"));
    }

    public PageResult<Employee> search(String name, String empNo, Long departmentId, 
                                        String status, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Employee> pageResult = employeeRepository.searchEmployees(
            name == null || name.isEmpty() ? null : name,
            empNo == null || empNo.isEmpty() ? null : empNo,
            departmentId,
            status == null || status.isEmpty() ? null : status,
            pageRequest
        );
        return new PageResult<>(pageResult.getContent(), pageResult.getTotalElements(), page, size);
    }

    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    public Optional<Employee> findByEmpNo(String empNo) {
        return employeeRepository.findByEmpNo(empNo);
    }

    @Transactional
    public Employee save(Employee employee) {
        if (employee.getId() == null) {
            // 新增时生成工号
            if (employee.getEmpNo() == null || employee.getEmpNo().isEmpty()) {
                long count = employeeRepository.count();
                employee.setEmpNo("EMP" + String.format("%04d", count + 1));
            } else if (employeeRepository.existsByEmpNo(employee.getEmpNo())) {
                throw new RuntimeException("工号已存在");
            }
        }
        // 设置部门名称
        if (employee.getDepartmentId() != null) {
            departmentRepository.findById(employee.getDepartmentId())
                .ifPresent(dept -> employee.setDepartmentName(dept.getName()));
        }
        return employeeRepository.save(employee);
    }

    @Transactional
    public void deleteById(Long id) {
        employeeRepository.deleteById(id);
    }

    public long count() {
        return employeeRepository.count();
    }

    public long countByStatus(String status) {
        return employeeRepository.countByStatus(status);
    }
}
