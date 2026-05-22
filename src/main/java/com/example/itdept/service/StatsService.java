package com.example.itdept.service;

import com.example.itdept.dto.DepartmentStatsDTO;
import com.example.itdept.dto.StatsOverviewResponse;
import com.example.itdept.enums.DepartmentStatus;
import com.example.itdept.model.ITDepartment;
import com.example.itdept.repository.ITDepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class StatsService {

    private static final Logger log = LoggerFactory.getLogger(StatsService.class);

    private final ITDepartmentRepository departmentRepository;

    public StatsService(ITDepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public StatsOverviewResponse getOverview() {
        log.debug("Computing stats overview");
        List<ITDepartment> all = departmentRepository.findAll();

        int totalEmployees = all.stream().mapToInt(ITDepartment::getEmployeeCount).sum();
        int totalDepts = all.size();

        long active       = all.stream().filter(d -> d.getStatus() == DepartmentStatus.ACTIVE).count();
        long overloaded   = all.stream().filter(d -> d.getStatus() == DepartmentStatus.OVERLOADED).count();
        long understaffed = all.stream().filter(d -> d.getStatus() == DepartmentStatus.UNDERSTAFFED).count();

        String mostOverloaded = all.stream()
                .max(Comparator.comparingInt(ITDepartment::getEmployeeCount))
                .map(ITDepartment::getName)
                .orElse("N/A");

        String leastStaffed = all.stream()
                .min(Comparator.comparingInt(ITDepartment::getEmployeeCount))
                .map(ITDepartment::getName)
                .orElse("N/A");

        double avg = totalDepts > 0 ? Math.round((totalEmployees * 10.0 / totalDepts)) / 10.0 : 0;

        return StatsOverviewResponse.builder()
                .totalEmployees(totalEmployees)
                .totalDepartments(totalDepts)
                .activeDepartments((int) active)
                .overloadedDepartments((int) overloaded)
                .understaffedDepartments((int) understaffed)
                .mostOverloadedDepartment(mostOverloaded)
                .leastStaffedDepartment(leastStaffed)
                .averageEmployeesPerDepartment(avg)
                .build();
    }

    public List<DepartmentStatsDTO> getDepartmentStats() {
        log.debug("Computing per-department stats");
        List<ITDepartment> all = departmentRepository.findAllOrderByEmployeeCountDesc();
        int totalEmployees = all.stream().mapToInt(ITDepartment::getEmployeeCount).sum();

        AtomicInteger rankCounter = new AtomicInteger(1);
        return all.stream()
                .map(d -> {
                    double share = totalEmployees > 0
                            ? Math.round((d.getEmployeeCount() * 100.0 / totalEmployees) * 10.0) / 10.0
                            : 0.0;
                    return DepartmentStatsDTO.builder()
                            .id(d.getId())
                            .name(d.getName())
                            .managerName(d.getManagerName())
                            .employeeCount(d.getEmployeeCount())
                            .status(d.getStatus())
                            .employeeSharePercent(share)
                            .rank(rankCounter.getAndIncrement())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
