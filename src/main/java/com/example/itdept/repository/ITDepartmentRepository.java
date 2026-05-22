package com.example.itdept.repository;

import com.example.itdept.enums.DepartmentStatus;
import com.example.itdept.model.ITDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ITDepartmentRepository extends JpaRepository<ITDepartment, Long> {

    boolean existsByName(String name);

    List<ITDepartment> findByStatus(DepartmentStatus status);

    @Query("SELECT d FROM ITDepartment d ORDER BY d.employeeCount DESC")
    List<ITDepartment> findAllOrderByEmployeeCountDesc();

    @Query("SELECT d FROM ITDepartment d ORDER BY d.employeeCount ASC")
    List<ITDepartment> findAllOrderByEmployeeCountAsc();

    @Query("SELECT SUM(d.employeeCount) FROM ITDepartment d")
    Optional<Integer> sumEmployeeCount();
}
