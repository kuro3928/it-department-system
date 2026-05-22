package com.example.itdept.dto;

import com.example.itdept.enums.DepartmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentStatsDTO {
    private Long id;
    private String name;
    private String managerName;
    private int employeeCount;
    private DepartmentStatus status;
    private double employeeSharePercent;
    private int rank;
}
