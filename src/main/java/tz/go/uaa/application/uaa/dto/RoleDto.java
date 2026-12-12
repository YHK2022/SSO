package tz.go.uaa.application.uaa.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class RoleDto {

    private String uid;
    private String name;
    private String displayName;

    private List<PermissionDto> permissionDtoList = new ArrayList<>();;
}