package tz.go.uaa.application.uaa.service;

import tz.go.uaa.application.uaa.dto.Oauth2ClientDto;
import tz.go.uaa.application.uaa.dto.Oauth2ClientPasswordDto;
import org.springframework.http.ResponseEntity;

public interface Oauth2ClientService {

    ResponseEntity<Boolean> seedDefaultRegisteredOauth2Clients();

    ResponseEntity<Oauth2ClientDto> generateOauth2Client();

    ResponseEntity<Oauth2ClientPasswordDto> reGenerateOauth2ClientSecrete(String id);

    ResponseEntity<Oauth2ClientDto> findRegisteredClient(String id);

    ResponseEntity<Boolean> delete(String id);

}