package com.example.itdept.config;

import com.example.itdept.enums.DepartmentStatus;
import com.example.itdept.model.*;
import com.example.itdept.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ITDepartmentRepository departmentRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(PermissionRepository permissionRepository,
                           RoleRepository roleRepository,
                           UserRepository userRepository,
                           ITDepartmentRepository departmentRepository,
                           BCryptPasswordEncoder passwordEncoder) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        log.info("=== Initializing seed data ===");

        // --- Permissions ---
        Permission deptRead   = getOrCreatePermission("DEPT_READ",   "Read departments");
        Permission deptCreate = getOrCreatePermission("DEPT_CREATE", "Create departments");
        Permission deptUpdate = getOrCreatePermission("DEPT_UPDATE", "Update departments");
        Permission deptDelete = getOrCreatePermission("DEPT_DELETE", "Delete departments");
        Permission statsView  = getOrCreatePermission("STATS_VIEW",  "View statistics");

        // --- Roles ---
        Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> {
            Role role = new Role("ADMIN");
            role.setPermissions(Set.of(deptRead, deptCreate, deptUpdate, deptDelete, statsView));
            log.info("Created ADMIN role");
            return roleRepository.save(role);
        });

        Role userRole = roleRepository.findByName("USER").orElseGet(() -> {
            Role role = new Role("USER");
            role.setPermissions(Set.of(deptRead, statsView));
            log.info("Created USER role");
            return roleRepository.save(role);
        });

        // --- Users ---
        if (userRepository.findByUsername("admin") == null) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("12345678"))
                    .enabled(true)
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
            log.info("Created admin user (password: 12345678)");
        }

        if (userRepository.findByUsername("user") == null) {
            User user = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("12345678"))
                    .enabled(true)
                    .roles(Set.of(userRole))
                    .build();
            userRepository.save(user);
            log.info("Created regular user (password: 12345678)");
        }

        // --- Departments ---
        if (departmentRepository.count() == 0) {
            List<ITDepartment> departments = List.of(
                ITDepartment.builder()
                    .name("Service Desk")
                    .employeeCount(15)
                    .managerName("Alice Johnson")
                    .status(DepartmentStatus.ACTIVE)
                    .build(),
                ITDepartment.builder()
                    .name("Onsite")
                    .employeeCount(8)
                    .managerName("Bob Smith")
                    .status(DepartmentStatus.UNDERSTAFFED)
                    .build(),
                ITDepartment.builder()
                    .name("Network")
                    .employeeCount(12)
                    .managerName("Carol White")
                    .status(DepartmentStatus.ACTIVE)
                    .build(),
                ITDepartment.builder()
                    .name("Wintel")
                    .employeeCount(10)
                    .managerName("David Brown")
                    .status(DepartmentStatus.OVERLOADED)
                    .build()
            );
            departmentRepository.saveAll(departments);
            log.info("Seeded {} IT departments", departments.size());
        } else {
            log.info("Departments already exist, skipping seed");
        }

        log.info("=== Seed data initialization complete ===");
    }

    private Permission getOrCreatePermission(String name, String description) {
        return permissionRepository.findByName(name).orElseGet(() -> {
            Permission p = new Permission(name, description);
            log.debug("Created permission: {}", name);
            return permissionRepository.save(p);
        });
    }
}
