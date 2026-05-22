package com.example.itdept.dto;

import com.example.itdept.enums.DepartmentStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DepartmentRequest {

    @NotBlank(message = "Department name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Min(value = 0, message = "Employee count cannot be negative")
    private int employeeCount;

    @Size(max = 100, message = "Manager name must be under 100 characters")
    private String managerName;

    @NotNull(message = "Status is required")
    private DepartmentStatus status;
}
