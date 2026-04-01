package com.hrms.service;

import com.hrms.entity.Department;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @PostConstruct
    @Transactional
    public void initDefaultDepartments() {
        if (departmentRepository.count() == 0) {
            Department tech = new Department();
            tech.setName("技术部");
            tech.setCode("TECH");
            tech.setDescription("负责公司技术研发工作");
            tech.setLeader("张三");
            tech.setPhone("010-12345678");
            tech.setSort(1);
            departmentRepository.save(tech);

            Department hr = new Department();
            hr.setName("人力资源部");
            hr.setCode("HR");
            hr.setDescription("负责公司人力资源管理工作");
            hr.setLeader("李四");
            hr.setPhone("010-12345679");
            hr.setSort(2);
            departmentRepository.save(hr);

            Department finance = new Department();
            finance.setName("财务部");
            finance.setCode("FIN");
            finance.setDescription("负责公司财务管理工作");
            finance.setLeader("王五");
            finance.setPhone("010-12345680");
            finance.setSort(3);
            departmentRepository.save(finance);

            Department sales = new Department();
            sales.setName("销售部");
            sales.setCode("SALES");
            sales.setDescription("负责公司销售业务工作");
            sales.setLeader("赵六");
            sales.setPhone("010-12345681");
            sales.setSort(4);
            departmentRepository.save(sales);
        }
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public List<Department> findByStatus(Integer status) {
        return departmentRepository.findByStatus(status);
    }

    public Optional<Department> findById(Long id) {
        return departmentRepository.findById(id);
    }

    @Transactional
    public Department save(Department department) {
        if (department.getId() == null && department.getCode() != null 
            && departmentRepository.existsByCode(department.getCode())) {
            throw new RuntimeException("部门编码已存在");
        }
        return departmentRepository.save(department);
    }

    @Transactional
    public void deleteById(Long id) {
        long count = employeeRepository.countByDepartmentId(id);
        if (count > 0) {
            throw new RuntimeException("该部门下还有员工，无法删除");
        }
        departmentRepository.deleteById(id);
    }

    public long count() {
        return departmentRepository.count();
    }
}
