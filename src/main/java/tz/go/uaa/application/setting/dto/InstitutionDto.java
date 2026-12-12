package tz.go.uaa.application.setting.dto;

import tz.go.uaa.application.enums.AuthenticationType;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class InstitutionDto {

    private String uid;

    private String voteCode;

    private String logo;

    private String name;

    private String shortForm;

    private String email;

    private String phone;

    private String ldapServerUid;

    private AuthenticationType authenticationType;

}