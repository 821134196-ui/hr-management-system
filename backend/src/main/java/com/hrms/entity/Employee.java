package com.hrms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String empNo; // 员工工号

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 10)
    private String gender; // 男/女

    @Column(length = 18)
    private String idCard; // 身份证号

    private LocalDate birthDate;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(length = 200)
    private String address;

    private Long departmentId;

    @Column(length = 100)
    private String departmentName;

    @Column(length = 50)
    private String position; // 职位

    @Column(precision = 10, scale = 2)
    private BigDecimal salary;

    private LocalDate entryDate; // 入职日期

    @Column(length = 20)
    private String status = "在职"; // 在职/离职/试用期

    @Column(length = 200)
    private String avatar;

    @Column(length = 50)
    private String education; // 学历

    @Column(length = 100)
    private String university; // 毕业院校

    @Column(length = 50)
    private String major; // 专业

    @Column(length = 500)
    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
