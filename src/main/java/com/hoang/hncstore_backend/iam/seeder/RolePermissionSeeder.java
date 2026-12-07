package com.hoang.hncstore_backend.iam.seeder;

import com.hoang.hncstore_backend.iam.entity.Permission;
import com.hoang.hncstore_backend.iam.entity.Role;
import com.hoang.hncstore_backend.iam.enums.PermissionEnum;
import com.hoang.hncstore_backend.iam.enums.RoleEnum;
import com.hoang.hncstore_backend.iam.repository.PermissionRepository;
import com.hoang.hncstore_backend.iam.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class RolePermissionSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Map<PermissionEnum, Permission> permissionMap = seedPermissions();
        seedRoles(permissionMap);
    }

    private Map<PermissionEnum, Permission> seedPermissions() {
        Map<PermissionEnum, Permission> permissionMap = new EnumMap<>(PermissionEnum.class);

        for (PermissionEnum permissionEnum : PermissionEnum.values()) {
            Permission permission = permissionRepository.findByName(permissionEnum.name())
                    .orElseGet(() -> permissionRepository.save(
                            Permission.builder()
                                    .name(permissionEnum.name())
                                    .description(permissionEnum.getDescription())
                                    .build()
                    ));
            permissionMap.put(permissionEnum, permission);
        }

        return permissionMap;
    }

    private void seedRoles(Map<PermissionEnum, Permission> permissionMap) {
        for (RoleEnum roleEnum : RoleEnum.values()) {
            Role role = roleRepository.findByName(roleEnum.name())
                    .orElseGet(() -> Role.builder()
                            .name(roleEnum.name())
                            .description(roleEnum.getDescription())
                            .permissions(new HashSet<>())
                            .build());

            for (PermissionEnum defaultPermissionEnum : roleEnum.getDefaultPermissions()) {
                Permission permission = permissionMap.get(defaultPermissionEnum);
                if (permission != null && !role.getPermissions().contains(permission)) {
                    role.getPermissions().add(permission);
                }
            }
            roleRepository.save(role);
        }

        log.info("Seeded roles and permissions");
    }

}
