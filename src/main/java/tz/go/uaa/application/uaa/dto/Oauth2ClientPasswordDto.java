package tz.go.uaa.application.uaa.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Oauth2ClientPasswordDto {

    private String id;
    private String clientId;
    private String clientSecret;
}