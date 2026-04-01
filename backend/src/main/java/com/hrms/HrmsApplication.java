package com.hrms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HrmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(HrmsApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("✅ Startup Success!");
        System.out.println("📡 Backend API: http://localhost:8080");
        System.out.println("========================================\n");
    }
}
