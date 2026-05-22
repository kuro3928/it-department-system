package com.example.itdept.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatsOverviewResponse {
    private int totalEmployees;
    private int totalDepartments;
    private int activeDepartments;
    private int overloadedDepartments;
    private int understaffedDepartments;
    private String mostOverloadedDepartment;
    private String leastStaffedDepartment;
    private double averageEmployeesPerDepartment;
}
