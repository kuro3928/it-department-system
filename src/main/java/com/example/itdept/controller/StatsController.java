package com.example.itdept.controller;

import com.example.itdept.dto.DepartmentStatsDTO;
import com.example.itdept.dto.StatsOverviewResponse;
import com.example.itdept.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Statistics", description = "Employee and department statistics")
public class StatsController {

    private static final Logger log = LoggerFactory.getLogger(StatsController.class);
    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    @Operation(
        summary = "Global overview",
        description = "Returns totals: employee count, department counts by status, most/least staffed department."
    )
    public ResponseEntity<StatsOverviewResponse> getOverview() {
        log.info("GET /api/stats/overview");
        return ResponseEntity.ok(statsService.getOverview());
    }

    @GetMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Department breakdown (ADMIN only)",
        description = "Returns each department ranked by employee count with share percentages."
    )
    public ResponseEntity<List<DepartmentStatsDTO>> getDepartmentStats() {
        log.info("GET /api/stats/departments");
        return ResponseEntity.ok(statsService.getDepartmentStats());
    }
}
