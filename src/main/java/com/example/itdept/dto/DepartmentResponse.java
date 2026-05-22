package com.example.itdept.dto;

import com.example.itdept.enums.DepartmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentResponse {
    private Long id;
    private String name;
    private int employeeCount;
    private String managerName;
    private DepartmentStatus status;
    private LocalDateTime createdAt;
    private double employeeSharePercent;
}
