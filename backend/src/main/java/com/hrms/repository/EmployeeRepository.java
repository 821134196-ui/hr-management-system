package com.hrms.repository;

import com.hrms.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    Optional<Employee> findByEmpNo(String empNo);
    
    boolean existsByEmpNo(String empNo);
    
    List<Employee> findByDepartmentId(Long departmentId);
    
    List<Employee> findByStatus(String status);
    
    @Query("SELECT e FROM Employee e WHERE " +
           "(:name IS NULL OR e.name LIKE %:name%) AND " +
           "(:empNo IS NULL OR e.empNo LIKE %:empNo%) AND " +
           "(:departmentId IS NULL OR e.departmentId = :departmentId) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<Employee> searchEmployees(@Param("name") String name,
                                   @Param("empNo") String empNo,
                                   @Param("departmentId") Long departmentId,
                                   @Param("status") String status,
                                   Pageable pageable);
    
    long countByStatus(String status);
    
    long countByDepartmentId(Long departmentId);
}
