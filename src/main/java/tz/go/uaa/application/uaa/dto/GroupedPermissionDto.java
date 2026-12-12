package tz.go.uaa.application.uaa.dto;

import tz.go.uaa.application.entity.Permission;
import tz.go.uaa.application.enums.AppModule;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GroupedPermissionDto {

    private AppModule module;

    private List<Permission> permissions = new ArrayList<>();;

    public GroupedPermissionDto() {
    }

    public GroupedPermissionDto(AppModule appModule, List<Permission> permissions) {
        this.module = appModule;
        this.permissions = permissions;
    }

}