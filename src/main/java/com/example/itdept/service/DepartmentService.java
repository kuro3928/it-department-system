package com.example.itdept.service;

import com.example.itdept.dto.DepartmentRequest;
import com.example.itdept.dto.DepartmentResponse;
import com.example.itdept.exception.BadRequestException;
import com.example.itdept.exception.NotFoundException;
import com.example.itdept.model.ITDepartment;
import com.example.itdept.repository.ITDepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);

    private final ITDepartmentRepository departmentRepository;

    public DepartmentService(ITDepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        log.debug("Fetching all departments");
        int total = departmentRepository.sumEmployeeCount().orElse(1);
        return departmentRepository.findAll().stream()
                .map(d -> toResponse(d, total))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        log.debug("Fetching department id={}", id);
        ITDepartment dept = departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Department not found with id: " + id));
        int total = departmentRepository.sumEmployeeCount().orElse(1);
        return toResponse(dept, total);
    }

    public DepartmentResponse create(DepartmentRequest request) {
        log.info("Creating department: {}", request.getName());
        if (departmentRepository.existsByName(request.getName())) {
            throw new BadRequestException("Department with name '" + request.getName() + "' already exists");
        }
        ITDepartment dept = ITDepartment.builder()
                .name(request.getName())
                .employeeCount(request.getEmployeeCount())
                .managerName(request.getManagerName())
                .status(request.getStatus())
                .build();
        dept = departmentRepository.save(dept);
        int total = departmentRepository.sumEmployeeCount().orElse(1);
        log.info("Department created with id={}", dept.getId());
        return toResponse(dept, total);
    }

    public DepartmentResponse update(Long id, DepartmentRequest request) {
        log.info("Updating department id={}", id);
        ITDepartment dept = departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Department not found with id: " + id));

        // Allow rename only if the new name doesn't conflict with another record
        if (!dept.getName().equals(request.getName()) && departmentRepository.existsByName(request.getName())) {
            throw new BadRequestException("Department with name '" + request.getName() + "' already exists");
        }

        dept.setName(request.getName());
        dept.setEmployeeCount(request.getEmployeeCount());
        dept.setManagerName(request.getManagerName());
        dept.setStatus(request.getStatus());
        dept = departmentRepository.save(dept);

        int total = departmentRepository.sumEmployeeCount().orElse(1);
        log.info("Department id={} updated", id);
        return toResponse(dept, total);
    }

    public void delete(Long id) {
        log.info("Deleting department id={}", id);
        if (!departmentRepository.existsById(id)) {
            throw new NotFoundException("Department not found with id: " + id);
        }
        departmentRepository.deleteById(id);
        log.info("Department id={} deleted", id);
    }

    // --- Mapper ---
    private DepartmentResponse toResponse(ITDepartment dept, int totalEmployees) {
        double share = totalEmployees > 0
                ? Math.round((dept.getEmployeeCount() * 100.0 / totalEmployees) * 10.0) / 10.0
                : 0.0;
        return DepartmentResponse.builder()
                .id(dept.getId())
                .name(dept.getName())
                .employeeCount(dept.getEmployeeCount())
                .managerName(dept.getManagerName())
                .status(dept.getStatus())
                .createdAt(dept.getCreatedAt())
                .employeeSharePercent(share)
                .build();
    }
}
