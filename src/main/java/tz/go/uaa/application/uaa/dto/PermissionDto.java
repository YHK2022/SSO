package tz.go.uaa.application.uaa.dto;

import tz.go.uaa.application.enums.AppModule;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PermissionDto {

    private Long id;

    private String uid;

    private AppModule module;

    @NotNull
    private String name;

    @NotNull
    private String displayName;

    private boolean superAdminOnly;

    public PermissionDto() {
    }

    public PermissionDto(String name, AppModule appModule, String displayName) {
        this(name, appModule, displayName, false);
    }

    public PermissionDto(String name, AppModule appModule, String displayName, boolean superAdminOnly) {
        this.name = name;
        this.module = appModule;
        this.displayName = displayName;
        this.superAdminOnly = superAdminOnly;
    }

    public PermissionDto(String name, String displayName) {
        this.name = name;
        this.displayName = displayName;
    }

}