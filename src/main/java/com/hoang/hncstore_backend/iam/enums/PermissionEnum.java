package com.hoang.hncstore_backend.iam.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum PermissionEnum {
    ROLE_CREATE("Tao vai tro"),
    ROLE_UPDATE("Cap nhat vai tro"),
    ROLE_DELETE("Xoa vai tro");

    private final String description;

}
