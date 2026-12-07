package com.hoang.hncstore_backend.iam.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

@AllArgsConstructor
@Getter
public enum RoleEnum {
    ADMIN(
            "Quan tri vien he thong",
            Set.of(
                    PermissionEnum.ROLE_CREATE,
                    PermissionEnum.ROLE_UPDATE,
                    PermissionEnum.ROLE_DELETE
            )
    ),
    CUSTOMER(
            "Khach hang",
            Set.of()
    );

    private final String description;
    private final Set<PermissionEnum> defaultPermissions;
}
