package tz.go.uaa.application.setting.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LdapServerDto {

    private String uid;

    @NotNull(message = "Server name is required")
    private String name;

    private String rootDn;
    private String baseDn;
    private String url;
    private String userDn;
    private String userPass;
    private String userSearchBase;
    private String userSearchFilter;
    private Boolean anonymous;
}